process.env.JWT_SECRET = 'test_secret_key';

const test = require('node:test');
const assert = require('node:assert/strict');
const jwt = require('jsonwebtoken');
const { Op } = require('sequelize');
const app = require('../src/index');
const { db } = require('../src/models');
const HewanService = require('../src/services/hewan.service');

let server;
let baseUrl;
const validToken = jwt.sign({ id: 'u1', username: 'admin' }, process.env.JWT_SECRET);

test.before(async () => {
  await new Promise((resolve) => {
    server = app.listen(0, '127.0.0.1', () => {
      baseUrl = `http://127.0.0.1:${server.address().port}`;
      resolve();
    });
  });
});

test.after(async () => {
  await new Promise((resolve) => server.close(resolve));
});

test('GET /api/v1/hewan rejects missing and invalid JWT', async () => {
  const noToken = await fetch(`${baseUrl}/api/v1/hewan`);
  assert.equal(noToken.status, 401);

  const badToken = await fetch(`${baseUrl}/api/v1/hewan`, {
    headers: { Authorization: 'Bearer invalid.jwt.token' }
  });
  assert.equal(badToken.status, 403);
});

test('POST /api/v1/auth/login validates email and password', async () => {
  const res = await fetch(`${baseUrl}/api/v1/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email: 'not-an-email', password: '' })
  });
  assert.equal(res.status, 400);
  const body = await res.json();
  assert.equal(body.success, false);
  assert.ok(body.message);
});

test('POST /api/v1/hewan validates body fields', async () => {
  const res = await fetch(`${baseUrl}/api/v1/hewan`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${validToken}`
    },
    body: JSON.stringify({ nama: '', jenis: 'Sapi', harga: -10 })
  });
  assert.equal(res.status, 400);
  const body = await res.json();
  assert.equal(body.success, false);
  assert.equal(body.message, 'Nama hewan wajib diisi');
});

test('GET /api/v1/hewan builds escaped search and status filters', async () => {
  let capturedWhere;
  const origFindAll = db.Hewan.findAll;
  db.Hewan.findAll = async (opts) => {
    capturedWhere = opts.where;
    return [];
  };

  try {
    const res = await fetch(`${baseUrl}/api/v1/hewan?search=sapi_100%25&status=tersedia`, {
      headers: { Authorization: `Bearer ${validToken}` }
    });
    assert.equal(res.status, 200);
    assert.equal(capturedWhere.status, 'tersedia');
    assert.deepEqual(capturedWhere[Op.or], [
      { nama: { [Op.like]: '%sapi\\_100\\%%' } },
      { jenis: { [Op.like]: '%sapi\\_100\\%%' } }
    ]);
  } finally {
    db.Hewan.findAll = origFindAll;
  }
});

test('GET /api/v1/hewan/:id returns 400 for non-integer id and 404 when missing', async () => {
  const badId = await fetch(`${baseUrl}/api/v1/hewan/abc`, {
    headers: { Authorization: `Bearer ${validToken}` }
  });
  assert.equal(badId.status, 400);

  const origFindByPk = db.Hewan.findByPk;
  db.Hewan.findByPk = async () => null;
  try {
    const missing = await fetch(`${baseUrl}/api/v1/hewan/999`, {
      headers: { Authorization: `Bearer ${validToken}` }
    });
    assert.equal(missing.status, 404);
  } finally {
    db.Hewan.findByPk = origFindByPk;
  }
});

test('pickHewanPayload strips unexpected fields and normalizes blank tanggal_lahir', () => {
  const clean = HewanService.pickHewanPayload({
    id: 99,
    nama: " Sapi O'Neil ",
    jenis: 'Limosin',
    harga: '25000000',
    tanggal_lahir: '',
    status: '',
    createdAt: '2020-01-01'
  });
  assert.deepEqual(clean, {
    nama: "Sapi O'Neil",
    jenis: 'Limosin',
    harga: 25000000,
    tanggal_lahir: null
  });
});

test('returns JSON 400 on malformed JSON and JSON 404 on unknown routes', async () => {
  const badJson = await fetch(`${baseUrl}/api/v1/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: '{invalid'
  });
  assert.equal(badJson.status, 400);

  const notFound = await fetch(`${baseUrl}/api/v1/tidak-ada`);
  assert.equal(notFound.status, 404);
});
