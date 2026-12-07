require('dotenv').config();
const express = require('express');
const { connectDB, db } = require('./models');
const routes = require('./routes/v1');

const app = express();
app.use(express.json());

app.get('/health', async (req, res) => {
  try {
    await db.sequelize.authenticate();
    res.status(200).json({
      status: 'UP',
      message: 'Server and Database are running smoothly',
      timestamp: new Date().toISOString(),
      database: 'Connected'
    });
  } catch (error) {
    res.status(503).json({
      status: 'DOWN',
      message: 'Database connection failed',
      timestamp: new Date().toISOString(),
      error: error.message
    });
  }
});

app.use('/api/v1', routes);

app.use((req, res) => {
  res.status(404).json({ success: false, message: 'Endpoint tidak ditemukan' });
});

app.use((err, req, res, next) => {
  if (err instanceof SyntaxError && err.status === 400 && 'body' in err) {
    return res.status(400).json({ success: false, message: 'Format JSON tidak valid' });
  }
  console.error(err);
  res.status(err.statusCode || 500).json({
    success: false,
    message: err.statusCode ? err.message : 'Terjadi kesalahan pada server'
  });
});

if (require.main === module) {
  if (!process.env.JWT_SECRET) {
    console.error('JWT_SECRET belum dikonfigurasi di .env');
    process.exit(1);
  }
  connectDB();
  const PORT = process.env.PORT || 3000;
  app.listen(PORT, () => {
    console.log(`Server running on port ${PORT}`);
  });
}

module.exports = app;
