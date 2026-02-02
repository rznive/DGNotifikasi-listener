const express = require("express");
const router = express.Router();
const { addNotification, getNotifications } = require("../controllers/notificationController");

router.post("/notifications", addNotification);
router.get("/notifications", getNotifications);

module.exports = router;
