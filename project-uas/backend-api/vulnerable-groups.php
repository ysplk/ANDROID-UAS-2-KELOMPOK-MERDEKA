<?php
require_once 'config.php';
$stmt = $pdo->query("SELECT * FROM vulnerable_groups");
$groups = $stmt->fetchAll();
sendResponse("success", "Kelompok rentan berhasil dimuat", $groups);
?>
