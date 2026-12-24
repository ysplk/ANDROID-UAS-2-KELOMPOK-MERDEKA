<?php
require_once 'config.php';

$method = $_SERVER['REQUEST_METHOD'];

switch ($method) {
    case 'GET':
        if (isset($_GET['id'])) {
            $id = intval($_GET['id']);
            $stmt = $pdo->prepare("SELECT r.*, c.name as cat_name, v.name as vul_name, u.name as user_name, u.email as user_email
                FROM reports r
                LEFT JOIN categories c ON r.category_id = c.id
                LEFT JOIN vulnerable_groups v ON r.vulnerable_group_id = v.id
                LEFT JOIN users u ON r.user_id = u.id
                WHERE r.id = ?");
            $stmt->execute([$id]);
            $report = $stmt->fetch();
            if ($report) {
                sendResponse("success", "Detail laporan berhasil dimuat", $report);
            } else {
                sendResponse("error", "Laporan tidak ditemukan", null, null, null, 404);
            }
        } else {
            $q = $_GET['q'] ?? '';
            $cat = $_GET['category_id'] ?? '';
            $priority = $_GET['priority'] ?? $_GET['filter'] ?? '';
            $status = $_GET['status'] ?? $_GET['sort'] ?? '';

            $sql = "SELECT r.*, c.name as cat_name, v.name as vul_name, u.name as user_name, u.email as user_email
                FROM reports r
                LEFT JOIN categories c ON r.category_id = c.id
                LEFT JOIN vulnerable_groups v ON r.vulnerable_group_id = v.id
                LEFT JOIN users u ON r.user_id = u.id WHERE 1=1";
            $params = [];

            if (!empty($q)) {
                $sql .= " AND (r.title LIKE ? OR r.description LIKE ? OR r.location LIKE ? OR v.name LIKE ?)";
                $params[] = "%$q%";
                $params[] = "%$q%";
                $params[] = "%$q%";
                $params[] = "%$q%";
            }
            if (!empty($cat)) {
                $sql .= " AND r.category_id = ?";
                $params[] = $cat;
            }
            if (!empty($priority)) {
                if ($priority === 'MERAH_KRITIS') $priority = 'Tinggi';
                else if ($priority === 'KUNING_DARURAT') $priority = 'Sedang';
                else if ($priority === 'HIJAU_TERTANGANI') $priority = 'Rendah';

                $sql .= " AND (r.priority = ? OR r.status = ?)";
                $params[] = $priority;
                $params[] = ($priority === 'Rendah') ? 'Selesai' : $priority;
            }

            $sql .= " ORDER BY r.id DESC";
            $stmt = $pdo->prepare($sql);
            $stmt->execute($params);
            $reports = $stmt->fetchAll();

            // Format relations
            $formatted = [];
            foreach ($reports as $r) {
                $formatted[] = [
                    "id" => intval($r['id']),
                    "title" => $r['title'],
                    "judul" => $r['title'],
                    "description" => $r['description'],
                    "deskripsi" => $r['description'],
                    "location" => $r['location'],
                    "lokasi" => $r['location'],
                    "category_id" => intval($r['category_id']),
                    "kategori_rentan_id" => intval($r['category_id']),
                    "vulnerable_group_id" => intval($r['vulnerable_group_id']),
                    "priority" => $r['priority'],
                    "status" => $r['status'],
                    "status_triage" => ($r['priority'] === 'Tinggi') ? 'MERAH_KRITIS' : (($r['priority'] === 'Sedang') ? 'KUNING_DARURAT' : 'HIJAU_TERTANGANI'),
                    "evidence_photo" => $r['evidence_photo'],
                    "bukti_foto_url" => $r['evidence_photo'],
                    "response_time_audit" => $r['response_time_audit'],
                    "created_at" => $r['created_at'],
                    "category" => ["id" => intval($r['category_id']), "name" => $r['cat_name'], "nama_kategori" => $r['cat_name']],
                    "kategori_rentan" => ["id" => intval($r['category_id']), "nama_kategori" => $r['cat_name'], "name" => $r['cat_name']],
                    "vulnerable_group" => ["id" => intval($r['vulnerable_group_id']), "name" => $r['vul_name'], "nama_kategori" => $r['vul_name']],
                    "user" => ["id" => intval($r['user_id']), "name" => $r['user_name'], "email" => $r['user_email']]
                ];
            }
            sendResponse("success", "Daftar laporan berhasil dimuat", $formatted, null, ["total" => count($formatted)]);
        }
        break;

    case 'POST':
        $input = json_decode(file_get_contents("php://input"), true);
        $title = $input['title'] ?? $input['judul'] ?? '';
        $desc = $input['description'] ?? $input['deskripsi'] ?? '';
        $loc = $input['location'] ?? $input['lokasi'] ?? '';
        $catId = $input['category_id'] ?? $input['kategori_rentan_id'] ?? 1;
        $vulId = $input['vulnerable_group_id'] ?? $input['kategori_rentan_id'] ?? 1;

        $priority = $input['priority'] ?? 'Tinggi';
        if (isset($input['status_triage'])) {
            if ($input['status_triage'] === 'MERAH_KRITIS') $priority = 'Tinggi';
            else if ($input['status_triage'] === 'KUNING_DARURAT') $priority = 'Sedang';
            else if ($input['status_triage'] === 'HIJAU_TERTANGANI') $priority = 'Rendah';
        }

        $status = $input['status'] ?? 'Pending';
        $photo = $input['evidence_photo'] ?? $input['bukti_foto_url'] ?? '';

        if (empty($title) || empty($desc) || empty($loc)) {
            sendResponse("error", "Field wajib tidak boleh kosong", null, ["field" => ["Required fields missing"]], null, 422);
        }

        $stmt = $pdo->prepare("INSERT INTO reports (user_id, title, description, location, category_id, vulnerable_group_id, priority, status, evidence_photo) VALUES (1, ?, ?, ?, ?, ?, ?, ?, ?)");
        $stmt->execute([$title, $desc, $loc, $catId, $vulId, $priority, $status, $photo]);
        $newId = $pdo->lastInsertId();

        sendResponse("success", "Laporan berhasil dibuat & ditriase", ["id" => intval($newId)], null, null, 201);
        break;

    case 'PUT':
        $input = json_decode(file_get_contents("php://input"), true);
        $id = intval($_GET['id'] ?? 0);
        $status = $input['status'] ?? 'Pending';
        $priority = $input['priority'] ?? 'Tinggi';

        if (isset($input['status_triage'])) {
            if ($input['status_triage'] === 'HIJAU_TERTANGANI') {
                $status = 'Selesai';
                $priority = 'Rendah';
            } else if ($input['status_triage'] === 'KUNING_DARURAT') {
                $status = 'Verified';
                $priority = 'Sedang';
            } else {
                $status = 'Pending';
                $priority = 'Tinggi';
            }
        }

        $stmt = $pdo->prepare("UPDATE reports SET status = ?, priority = ? WHERE id = ?");
        $stmt->execute([$status, $priority, $id]);

        sendResponse("success", "Laporan berhasil diperbarui", ["id" => $id]);
        break;

    case 'DELETE':
        $id = intval($_GET['id'] ?? 0);
        $stmt = $pdo->prepare("DELETE FROM reports WHERE id = ?");
        $stmt->execute([$id]);

        sendResponse("success", "Laporan berhasil dihapus", null);
        break;

    default:
        sendResponse("error", "Method not allowed", null, null, null, 405);
}
?>
