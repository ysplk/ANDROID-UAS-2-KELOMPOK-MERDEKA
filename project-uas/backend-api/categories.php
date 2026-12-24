<?php
require_once 'config.php';
$stmt = $pdo->query("SELECT * FROM categories");
$categories = $stmt->fetchAll();
sendResponse("success", "Kategori berhasil dimuat", $categories);
?>
