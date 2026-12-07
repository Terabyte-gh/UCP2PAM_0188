const AuthService = require('../services/auth.service');

function resolveAuthError(error) {
  if (error.statusCode) {
    return { status: error.statusCode, message: error.message };
  }
  if (error.name === 'SequelizeUniqueConstraintError') {
    return { status: 409, message: 'Email atau username sudah digunakan' };
  }
  if (error.name === 'SequelizeValidationError') {
    return { status: 400, message: error.errors?.[0]?.message || 'Data tidak valid' };
  }
  return { status: 500, message: 'Terjadi kesalahan pada server' };
}

exports.register = async (req, res) => {
  try {
    const user = await AuthService.register(req.body);
    res.status(201).json({ success: true, message: 'Registrasi Berhasil', data: user });
  } catch (error) {
    const { status, message } = resolveAuthError(error);
    res.status(status).json({ success: false, message });
  }
};

exports.login = async (req, res) => {
  try {
    const { email, password } = req.body;
    const result = await AuthService.login(email, password);
    res.status(200).json({ success: true, message: 'Login Berhasil', ...result });
  } catch (error) {
    const { status, message } = resolveAuthError(error);
    res.status(status).json({ success: false, message });
  }
};
