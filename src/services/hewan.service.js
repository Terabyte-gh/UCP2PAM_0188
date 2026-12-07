const { db } = require('../models');
const { Op } = require('sequelize');

function httpError(message, statusCode) {
  const err = new Error(message);
  err.statusCode = statusCode;
  return err;
}

function escapeLike(value) {
  return value.replace(/[\\%_]/g, '\\$&');
}

function pickHewanPayload(payload = {}) {
  const clean = {};
  if (payload.nama !== undefined) clean.nama = String(payload.nama).trim();
  if (payload.jenis !== undefined) clean.jenis = String(payload.jenis).trim();
  if (payload.harga !== undefined) clean.harga = Number.parseInt(payload.harga, 10);
  if (payload.tanggal_lahir !== undefined) {
    clean.tanggal_lahir = payload.tanggal_lahir === '' ? null : payload.tanggal_lahir;
  }
  if (payload.status !== undefined && payload.status !== '') {
    clean.status = payload.status;
  }
  return clean;
}

class HewanService {
  static async create(payload) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await db.Hewan.create(pickHewanPayload(payload), { transaction: t });
      await t.commit();
      return hewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async getAll({ search, status } = {}) {
    const where = {};
    if (search && search.trim()) {
      const pattern = `%${escapeLike(search.trim())}%`;
      where[Op.or] = [
        { nama: { [Op.like]: pattern } },
        { jenis: { [Op.like]: pattern } }
      ];
    }
    if (status && status.trim()) {
      where.status = status.trim();
    }

    return await db.Hewan.findAll({
      where,
      order: [['createdAt', 'DESC']]
    });
  }

  static async getById(id, transaction = null) {
    const hewan = await db.Hewan.findByPk(id, { transaction });
    if (!hewan) throw httpError('Hewan tidak ditemukan', 404);
    return hewan;
  }

  static async update(id, payload) {
    const clean = pickHewanPayload(payload);
    if (Object.keys(clean).length === 0) {
      throw httpError('Minimal satu field harus diisi untuk update', 400);
    }

    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, t);
      const updatedHewan = await hewan.update(clean, { transaction: t });
      await t.commit();
      return updatedHewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async delete(id) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, t);
      await hewan.destroy({ transaction: t });
      await t.commit();
      return { message: 'Data hewan berhasil dihapus' };
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }
}

HewanService.pickHewanPayload = pickHewanPayload;
module.exports = HewanService;
