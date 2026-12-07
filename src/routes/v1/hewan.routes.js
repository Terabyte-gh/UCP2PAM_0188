const express = require('express');
const router = express.Router();
const hewanController = require('../../controllers/hewan.controller');
const authMiddleware = require('../../middlewares/auth.middleware');
const hewanVal = require('../../validations/hewan.validation');
const validate = require('../../middlewares/validate.middleware');

router.use(authMiddleware);

router.get('/', hewanVal.listHewanQuery, validate, hewanController.getMany);
router.get('/:id', hewanVal.hewanIdParam, validate, hewanController.getOne);
router.post('/', hewanVal.createHewan, validate, hewanController.create);
router.put('/:id', hewanVal.updateHewan, validate, hewanController.update);
router.delete('/:id', hewanVal.hewanIdParam, validate, hewanController.remove);

module.exports = router;
