const express = require("express");
const app = express();
const notificationRoutes = require("./src/routes/notificationRoute");

app.use(express.json());
app.use("/api", notificationRoutes);

const PORT = process.env.PORT || 3000;
app.listen(PORT, () => {
  console.log(`Server running on port ${PORT}`);
});
