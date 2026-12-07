const { db } = require('../models');
const { Op } = require('sequelize');
const bcrypt = require('bcrypt');
const jwt = require('jsonwebtoken');

function httpError(message, statusCode) {
  const err = new Error(message);
  err.statusCode = statusCode;
  return err;
}

class AuthService {
  static async register(data) {
    const t = await db.sequelize.transaction();

    try {
      const existingUser = await db.Account.findOne({
        where: {
          [Op.or]: [
            { email: data.email },
            { username: data.username }
          ]
        },
        transaction: t,
        lock: true
      });

      if (existingUser) {
        if (existingUser.email === data.email) {
          throw httpError('Email sudah digunakan', 409);
        }
        if (existingUser.username === data.username) {
          throw httpError('Username sudah digunakan', 409);
        }
      }

      const hashedPassword = await bcrypt.hash(data.password, 10);

      const user = await db.Account.create({
        username: data.username,
        email: data.email,
        password: hashedPassword
      }, { transaction: t });

      await t.commit();

      const userJson = user.toJSON();
      delete userJson.password;
      return userJson;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async login(email, password) {
    if (!process.env.JWT_SECRET) {
      throw httpError('Konfigurasi JWT server belum lengkap', 500);
    }

    const user = await db.Account.findOne({ where: { email } });
    if (!user) throw httpError('User tidak ditemukan', 401);

    const isMatch = await bcrypt.compare(password, user.password);
    if (!isMatch) throw httpError('Password salah', 401);

    const token = jwt.sign(
      { id: user.id, username: user.username, email: user.email },
      process.env.JWT_SECRET,
      { expiresIn: '1d' }
    );

    return {
      token,
      user: { id: user.id, username: user.username, email: user.email }
    };
  }
}

module.exports = AuthService;
