-- Database Schema for SiagaWarga (Kasus 2: Sosial & Kemanusiaan)
CREATE DATABASE IF NOT EXISTS siagawarga_db;
USE siagawarga_db;

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('admin', 'volunteer', 'citizen') DEFAULT 'citizen',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT
);

CREATE TABLE IF NOT EXISTS vulnerable_groups (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT
);

CREATE TABLE IF NOT EXISTS reports (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    location VARCHAR(255) NOT NULL,
    category_id INT NOT NULL,
    vulnerable_group_id INT NOT NULL,
    priority ENUM('Tinggi', 'Sedang', 'Rendah') DEFAULT 'Tinggi',
    status ENUM('Pending', 'Verified', 'Disalurkan', 'Selesai') DEFAULT 'Pending',
    evidence_photo VARCHAR(255),
    response_time_audit VARCHAR(100) DEFAULT '15 menit',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE,
    FOREIGN KEY (vulnerable_group_id) REFERENCES vulnerable_groups(id) ON DELETE CASCADE
);

-- Seed Initial Users (Password: password123)
INSERT INTO users (id, name, email, password, role) VALUES
(1, 'Petugas Kemanusiaan', 'petugas@sigap.com', '$2y$10$w8rZ.9XkK6P1qR2sT3uV4e8y5Z6a7b8c9d0e1f2g3h4i5j6k7l8m9', 'admin'),
(2, 'Budi Santoso (Warga)', 'warga@sigap.com', '$2y$10$w8rZ.9XkK6P1qR2sT3uV4e8y5Z6a7b8c9d0e1f2g3h4i5j6k7l8m9', 'citizen');

-- Seed Initial Categories
INSERT INTO categories (id, name, description) VALUES
(1, 'Bencana Alam (Banjir/Gempa)', 'Darurat bencana alam dan evakuasi massal'),
(2, 'Evakuasi Medis Darurat', 'Kondisi sakit parah atau cedera berat'),
(3, 'Logistik & Pangan Darurat', 'Kekurangan suplai makanan, air bersih, dan obat'),
(4, 'Aksesibilitas Difabel & Evakuasi', 'Bantuan evakuasi khusus fasilitas ramah difabel');

-- Seed Initial Vulnerable Groups
INSERT INTO vulnerable_groups (id, name, description) VALUES
(1, 'Lansia (>60 Tahun)', 'Membutuhkan evakuasi dan akses mobilitas khusus'),
(2, 'Balita & Anak (<5 Tahun)', 'Membutuhkan nutrisi dan popok darurat'),
(3, 'Disabilitas', 'Membutuhkan kursi roda dan bantuan akses khusus'),
(4, 'Ibu Hamil & Menyusui', 'Membutuhkan asupan gizi dan perawatan medis khusus');

-- Seed Initial Reports
INSERT INTO reports (id, user_id, title, description, location, category_id, vulnerable_group_id, priority, status, evidence_photo, response_time_audit) VALUES
(1, 2, 'Evakuasi Lansia Panti Jompo Terendam Banjir', 'Banjir setinggi 1.8 meter merendam panti jompo. 12 lansia membutuhkan perahu evakuasi.', 'Jl. Melati RT 04/02, Kel. Sukamaju', 1, 1, 'Tinggi', 'Pending', 'https://images.unsplash.com/photo-1547683905-f686c993aae5', '15 menit'),
(2, 2, 'Kebutuhan Susu Formula & Popok Bayi Pengungsian', 'Sebanyak 8 balita di tenda pengungsian darurat memerlukan suplai susu formula khusus.', 'Posko Lapangan Gedung Serbaguna', 3, 2, 'Sedang', 'Verified', 'https://images.unsplash.com/photo-1488521787991-ed7bbaae773c', '45 menit'),
(3, 1, 'Bantuan Kursi Roda Warga Difabel Terdampak Gempa', 'Warga difabel korban gempa kehilangan akses kursi roda dan memerlukan mobilitas medis.', 4, 3, 'Rendah', 'Selesai', 'https://images.unsplash.com/photo-1584515979956-d9f6e5d09982', '20 menit');
