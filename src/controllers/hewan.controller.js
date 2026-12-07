const HewanService = require('../services/hewan.service');

function resolveHewanError(err) {
  if (err.statusCode) {
    return { status: err.statusCode, message: err.message };
  }
  if (err.name === 'SequelizeValidationError' || err.name === 'SequelizeDatabaseError') {
    return { status: 400, message: err.errors?.[0]?.message || 'Data hewan tidak valid' };
  }
  return { status: 500, message: 'Terjadi kesalahan pada server' };
}

exports.getMany = async (req, res) => {
  try {
    const data = await HewanService.getAll({
      search: req.query.search,
      status: req.query.status
    });
    res.json({ success: true, message: 'Data berhasil diambil!', data });
  } catch (err) {
    const { status, message } = resolveHewanError(err);
    res.status(status).json({ success: false, message });
  }
};

exports.getOne = async (req, res) => {
  try {
    const data = await HewanService.getById(req.params.id);
    res.json({ success: true, message: 'Data berhasil diambil!', data });
  } catch (err) {
    const { status, message } = resolveHewanError(err);
    res.status(status).json({ success: false, message });
  }
};

exports.create = async (req, res) => {
  try {
    const data = await HewanService.create(req.body);
    res.status(201).json({ success: true, message: 'Data berhasil ditambahkan!', data });
  } catch (err) {
    const { status, message } = resolveHewanError(err);
    res.status(status).json({ success: false, message });
  }
};

exports.update = async (req, res) => {
  try {
    const data = await HewanService.update(req.params.id, req.body);
    res.json({ success: true, message: 'Update berhasil', data });
  } catch (err) {
    const { status, message } = resolveHewanError(err);
    res.status(status).json({ success: false, message });
  }
};

exports.remove = async (req, res) => {
  try {
    const result = await HewanService.delete(req.params.id);
    res.json({ success: true, ...result });
  } catch (err) {
    const { status, message } = resolveHewanError(err);
    res.status(status).json({ success: false, message });
  }
};
