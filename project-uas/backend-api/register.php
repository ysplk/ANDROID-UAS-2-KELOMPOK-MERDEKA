<?php
require_once 'config.php';

$input = json_decode(file_get_contents("php://input"), true);
$name = $input['name'] ?? '';
$email = $input['email'] ?? '';
$pass = $input['password'] ?? '';

if (empty($name) || empty($email) || empty($pass)) {
    sendResponse("error", "Semua field wajib diisi", null, ["field" => ["All fields required"]], null, 422);
}

$stmt = $pdo->prepare("SELECT id FROM users WHERE email = ?");
$stmt->execute([$email]);
if ($stmt->fetch()) {
    sendResponse("error", "Email sudah terdaftar", null, ["email" => ["Already exists"]], null, 422);
}

$hashed = password_hash($pass, PASSWORD_BCRYPT);
$stmt = $pdo->prepare("INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, 'citizen')");
$stmt->execute([$name, $email, $hashed]);
$userId = $pdo->lastInsertId();

$stmtUser = $pdo->prepare("SELECT id, name, email, role FROM users WHERE id = ?");
$stmtUser->execute([$userId]);
$user = $stmtUser->fetch();

sendResponse("success", "Registrasi berhasil", [
    "token" => "bearer_token_" . base64_encode($user['email']),
    "user" => $user
], null, null, 201);
?>
