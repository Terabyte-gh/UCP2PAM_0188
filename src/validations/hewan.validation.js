const { body, param, query } = require('express-validator');

const STATUS_VALUES = ['tersedia', 'terjual'];

exports.hewanIdParam = [
  param('id').isInt({ min: 1 }).withMessage('ID hewan harus berupa angka bulat positif'),
];

exports.listHewanQuery = [
  query('search').optional().trim(),
  query('status')
    .optional({ values: 'falsy' })
    .isIn(STATUS_VALUES)
    .withMessage('Status harus tersedia atau terjual'),
];

exports.createHewan = [
  body('nama').trim().notEmpty().withMessage('Nama hewan wajib diisi'),
  body('jenis').trim().notEmpty().withMessage('Jenis hewan wajib diisi'),
  body('harga')
    .isInt({ min: 1, max: 2147483647 })
    .withMessage('Harga harus berupa angka bulat antara 1 sampai 2.147.483.647'),
  body('tanggal_lahir')
    .optional({ values: 'falsy' })
    .isDate({ format: 'YYYY-MM-DD', strictMode: true })
    .withMessage('Format tanggal salah (YYYY-MM-DD)'),
  body('status')
    .optional({ values: 'falsy' })
    .isIn(STATUS_VALUES)
    .withMessage('Status harus tersedia atau terjual'),
];

exports.updateHewan = [
  ...exports.hewanIdParam,
  body('nama').optional().trim().notEmpty().withMessage('Nama hewan tidak boleh kosong'),
  body('jenis').optional().trim().notEmpty().withMessage('Jenis hewan tidak boleh kosong'),
  body('harga')
    .optional()
    .isInt({ min: 1, max: 2147483647 })
    .withMessage('Harga harus berupa angka bulat antara 1 sampai 2.147.483.647'),
  body('tanggal_lahir')
    .optional({ values: 'falsy' })
    .isDate({ format: 'YYYY-MM-DD', strictMode: true })
    .withMessage('Format tanggal salah (YYYY-MM-DD)'),
  body('status')
    .optional({ values: 'falsy' })
    .isIn(STATUS_VALUES)
    .withMessage('Status harus tersedia atau terjual'),
];
