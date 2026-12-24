<?php
require_once 'config.php';

$input = json_decode(file_get_contents("php://input"), true);
$email = $input['email'] ?? '';
$pass = $input['password'] ?? '';

if (empty($email) || empty($pass)) {
    sendResponse("error", "Email dan password wajib diisi", null, ["field" => ["Email & password required"]], null, 422);
}

$stmt = $pdo->prepare("SELECT * FROM users WHERE email = ?");
$stmt->execute([$email]);
$user = $stmt->fetch();

if (!$user || !password_verify($pass, $user['password'])) {
    sendResponse("error", "Email atau password salah", null, ["auth" => ["Invalid credentials"]], null, 401);
}

unset($user['password']);
sendResponse("success", "Login berhasil", [
    "token" => "bearer_token_" . base64_encode($user['email']),
    "user" => $user
]);
?>
