const express = require('express');
const mysql = require('mysql2/promise');
const multer = require('multer');
const cors = require('cors');
const path = require('path');
const fs = require('fs');
const crypto = require('crypto');
require('dotenv').config();

const app = express();
const PORT = process.env.PORT || 3000;

app.use(cors());
app.use(express.json());
app.use(express.urlencoded({ extended: true }));

const profileImagesDir = path.join(__dirname, 'public', 'profile_images');
const serviceImagesDir = path.join(__dirname, 'public', 'service_images');
fs.mkdirSync(profileImagesDir, { recursive: true });
fs.mkdirSync(serviceImagesDir, { recursive: true });

app.use('/profile_images', express.static(profileImagesDir));
app.use('/service_images', express.static(serviceImagesDir));

const pool = mysql.createPool({
  host: process.env.DB_HOST || 'localhost',
  port: Number(process.env.DB_PORT || 3306),
  user: process.env.DB_USER || 'root',
  password: process.env.DB_PASSWORD || '',
  database: process.env.DB_NAME || 'db_jasa_online',
  waitForConnections: true,
  connectionLimit: 10
});

function hashPassword(password) {
  return crypto.createHash('md5').update(String(password)).digest('hex');
}

function makeStorage(targetDir) {
  return multer.diskStorage({
    destination: (_req, _file, cb) => cb(null, targetDir),
    filename: (_req, file, cb) => {
      const ext = path.extname(file.originalname || '.jpg') || '.jpg';
      cb(null, `file-${Date.now()}${ext}`);
    }
  });
}

const uploadProfile = multer({ storage: makeStorage(profileImagesDir) });
const uploadService = multer({ storage: makeStorage(serviceImagesDir) });

// GET /
app.get('/', (_req, res) => {
  res.json({
    message: 'Selamat datang di Online Service RESTful API',
    error: false
  });
});

// GET /users
app.get('/users', async (_req, res) => {
  try {
    const [rows] = await pool.query('SELECT * FROM tbl_user ORDER BY id DESC');
    res.json({
      message: 'Sukses menampilkan semua data user',
      error: false,
      data: rows
    });
  } catch (err) {
    res.status(500).json({ message: err.message, error: true });
  }
});

// GET /users/:user_id
app.get('/users/:user_id', async (req, res) => {
  try {
    const [rows] = await pool.query('SELECT * FROM tbl_user WHERE id = ?', [req.params.user_id]);
    if (rows.length === 0) {
      return res.json({ message: 'User tidak ditemukan', error: true, data: null });
    }
    res.json({
      message: 'Sukses menampilkan data user',
      error: false,
      data: rows[0]
    });
  } catch (err) {
    res.status(500).json({ message: err.message, error: true });
  }
});

// GET /login?email=...&password=...
app.get('/login', async (req, res) => {
  const { email, password } = req.query;
  if (!email || !password) {
    return res.json({
      message: 'Email dan password wajib diisi',
      error: true,
      data: null
    });
  }
  try {
    const hashed = hashPassword(password);
    const [rows] = await pool.query(
      'SELECT * FROM tbl_user WHERE email = ? AND (password = ? OR password = ?) LIMIT 1',
      [email, hashed, password]
    );
    if (rows.length === 0) {
      return res.json({
        message: 'Email atau password salah',
        error: true,
        data: null
      });
    }
    res.json({
      message: 'Login berhasil',
      error: false,
      data: rows[0]
    });
  } catch (err) {
    res.status(500).json({ message: err.message, error: true, data: null });
  }
});

// POST /users
app.post('/users', async (req, res) => {
  const {
    nama,
    tanggal_lahir,
    jenis_kelamin,
    nomor_hp,
    alamat,
    email,
    password
  } = req.body;

  if (!nama || !tanggal_lahir || !jenis_kelamin || !nomor_hp || !alamat || !email || !password) {
    return res.json({ message: 'Semua field wajib diisi', error: true });
  }

  try {
    const [existing] = await pool.query('SELECT id FROM tbl_user WHERE email = ?', [email]);
    if (existing.length > 0) {
      return res.json({ message: 'Email sudah terdaftar', error: true });
    }

    await pool.query(
      `INSERT INTO tbl_user (nama, tanggal_lahir, jenis_kelamin, nomor_hp, alamat, email, password, gambar)
       VALUES (?, ?, ?, ?, ?, ?, ?, '')`,
      [nama, tanggal_lahir, jenis_kelamin, nomor_hp, alamat, email, hashPassword(password)]
    );

    res.json({
      message: 'Berhasil mendaftarkan user',
      error: false
    });
  } catch (err) {
    res.status(500).json({ message: err.message, error: true });
  }
});

// PUT /users
app.put('/users', async (req, res) => {
  const {
    id,
    nama,
    tanggal_lahir,
    jenis_kelamin,
    nomor_hp,
    alamat,
    email,
    password
  } = req.body;

  if (!id || !nama || !tanggal_lahir || !jenis_kelamin || !nomor_hp || !alamat || !email) {
    return res.json({ message: 'Data user tidak lengkap', error: true });
  }

  try {
    if (password && String(password).trim() !== '') {
      await pool.query(
        `UPDATE tbl_user
         SET nama = ?, tanggal_lahir = ?, jenis_kelamin = ?, nomor_hp = ?, alamat = ?, email = ?, password = ?
         WHERE id = ?`,
        [nama, tanggal_lahir, jenis_kelamin, nomor_hp, alamat, email, hashPassword(password), id]
      );
    } else {
      await pool.query(
        `UPDATE tbl_user
         SET nama = ?, tanggal_lahir = ?, jenis_kelamin = ?, nomor_hp = ?, alamat = ?, email = ?
         WHERE id = ?`,
        [nama, tanggal_lahir, jenis_kelamin, nomor_hp, alamat, email, id]
      );
    }
    res.json({
      message: 'Berhasil mengubah data user',
      error: false
    });
  } catch (err) {
    res.status(500).json({ message: err.message, error: true });
  }
});

// PUT /users/photo (ubah foto profil)
app.put('/users/photo', uploadProfile.single('file'), async (req, res) => {
  const id = req.body.id;
  if (!id || !req.file) {
    return res.json({
      message: 'ID user dan file gambar wajib diisi',
      error: true,
      data: null
    });
  }

  try {
    await pool.query('UPDATE tbl_user SET gambar = ? WHERE id = ?', [req.file.filename, id]);
    const [rows] = await pool.query('SELECT * FROM tbl_user WHERE id = ?', [id]);
    res.json({
      message: 'Berhasil mengubah foto profil',
      error: false,
      data: rows[0] || null
    });
  } catch (err) {
    res.status(500).json({ message: err.message, error: true, data: null });
  }
});

// DELETE /users/:id
app.delete('/users/:id', async (req, res) => {
  try {
    await pool.query('DELETE FROM tbl_user WHERE id = ?', [req.params.id]);
    res.json({
      message: 'Berhasil menghapus user',
      error: false
    });
  } catch (err) {
    res.status(500).json({ message: err.message, error: true });
  }
});

// POST /services
app.post('/services', uploadService.single('file'), async (req, res) => {
  const {
    id_user,
    nama_jasa,
    deskripsi_singkat,
    uraian_deskripsi,
    rating
  } = req.body;

  if (!id_user || !nama_jasa || !deskripsi_singkat || !uraian_deskripsi) {
    return res.json({ message: 'Data jasa tidak lengkap', error: true });
  }

  const filename = req.file ? req.file.filename : (req.body.file || '');
  try {
    await pool.query(
      `INSERT INTO tbl_jasa (id_user, nama_jasa, deskripsi_singkat, uraian_deskripsi, rating, gambar)
       VALUES (?, ?, ?, ?, ?, ?)`,
      [id_user, nama_jasa, deskripsi_singkat, uraian_deskripsi, Number(rating || 0), filename]
    );
    res.json({
      message: 'Berhasil menambahkan jasa',
      error: false
    });
  } catch (err) {
    res.status(500).json({ message: err.message, error: true });
  }
});

const SERVICE_SELECT = `
  SELECT
    j.id,
    u.nama AS nama_penyedia,
    u.nomor_hp,
    j.nama_jasa,
    j.deskripsi_singkat,
    j.uraian_deskripsi,
    j.rating,
    j.gambar
  FROM tbl_jasa j
  INNER JOIN tbl_user u ON j.id_user = u.id
`;

// GET /services
app.get('/services', async (_req, res) => {
  try {
    const [rows] = await pool.query(`${SERVICE_SELECT} ORDER BY j.id DESC`);
    res.json({
      message: 'Sukses menampilkan semua data jasa',
      error: false,
      data: rows
    });
  } catch (err) {
    res.status(500).json({ message: err.message, error: true, data: [] });
  }
});

// GET /userServices/:id and GET /services/:id
async function getUserServicesHandler(req, res) {
  try {
    const [rows] = await pool.query(
      `${SERVICE_SELECT} WHERE j.id_user = ? ORDER BY j.id DESC`,
      [req.params.id]
    );
    res.json({
      message: 'Sukses menampilkan semua data jasa pengguna',
      error: false,
      data: rows
    });
  } catch (err) {
    res.status(500).json({ message: err.message, error: true, data: [] });
  }
}
app.get('/userServices/:id', getUserServicesHandler);
app.get('/services/:id', getUserServicesHandler);

// PUT /services (multipart with image replacement)
app.put('/services', uploadService.single('file'), async (req, res) => {
  const idJasa = req.body.id || req.body.id_jasa;
  const { nama_jasa, deskripsi_singkat, uraian_deskripsi } = req.body;

  if (!idJasa || !nama_jasa || !deskripsi_singkat || !uraian_deskripsi) {
    return res.json({ message: 'Data jasa tidak lengkap', error: true });
  }

  try {
    if (req.file) {
      await pool.query(
        `UPDATE tbl_jasa
         SET nama_jasa = ?, deskripsi_singkat = ?, uraian_deskripsi = ?, gambar = ?
         WHERE id = ?`,
        [nama_jasa, deskripsi_singkat, uraian_deskripsi, req.file.filename, idJasa]
      );
    } else {
      await pool.query(
        `UPDATE tbl_jasa
         SET nama_jasa = ?, deskripsi_singkat = ?, uraian_deskripsi = ?
         WHERE id = ?`,
        [nama_jasa, deskripsi_singkat, uraian_deskripsi, idJasa]
      );
    }
    res.json({
      message: 'Berhasil mengubah data jasa',
      error: false
    });
  } catch (err) {
    res.status(500).json({ message: err.message, error: true });
  }
});

// PUT /services/:id_jasa (text fields only)
app.put('/services/:id_jasa', async (req, res) => {
  const { nama_jasa, deskripsi_singkat, uraian_deskripsi } = req.body;
  if (!nama_jasa || !deskripsi_singkat || !uraian_deskripsi) {
    return res.json({ message: 'Data jasa tidak lengkap', error: true });
  }

  try {
    await pool.query(
      `UPDATE tbl_jasa
       SET nama_jasa = ?, deskripsi_singkat = ?, uraian_deskripsi = ?
       WHERE id = ?`,
      [nama_jasa, deskripsi_singkat, uraian_deskripsi, req.params.id_jasa]
    );
    res.json({
      message: 'Berhasil mengubah data jasa',
      error: false
    });
  } catch (err) {
    res.status(500).json({ message: err.message, error: true });
  }
});

// DELETE /services/:id_jasa
app.delete('/services/:id_jasa', async (req, res) => {
  try {
    await pool.query('DELETE FROM tbl_jasa WHERE id = ?', [req.params.id_jasa]);
    res.json({
      message: 'Berhasil menghapus jasa',
      error: false
    });
  } catch (err) {
    res.status(500).json({ message: err.message, error: true });
  }
});

app.listen(PORT, () => {
  console.log(`OnlineService API running on http://localhost:${PORT}`);
});
