const mongoose = require("mongoose");
const bcrypt = require("bcrypt");
require("dotenv").config();

const User = require("../models/user");

async function upsertAdminUsers() {
  const mongoUri = process.env.MONGO_URI;
  if (!mongoUri) {
    throw new Error("MONGO_URI is missing in .env");
  }

  await mongoose.connect(mongoUri);

  const plainPassword = "Admin@2026#MS";
  const passwordHash = await bcrypt.hash(plainPassword, 10);

  const hodEmail = process.env.HOD_EMAIL || "hod@example.com";
  const deanEmail = process.env.DEAN_EMAIL || "dean@example.com";

  const basePhoto =
    "https://cdn.pixabay.com/photo/2015/10/05/22/37/blank-profile-picture-973460_640.png";

  const payloads = [
    {
      fullName: "HOD User",
      email: hodEmail,
      phoneNo: "9876543210",
      age: 35,
      gender: "female",
      department: "it",
      subjects: ["Management"],
      role: "hod",
      photoUrl: basePhoto,
      password: passwordHash,
    },
    {
      fullName: "Dean User",
      email: deanEmail,
      phoneNo: "9876543211",
      age: 40,
      gender: "female",
      department: "it",
      subjects: ["Leadership"],
      role: "dean",
      photoUrl: basePhoto,
      password: passwordHash,
    },
  ];

  for (const payload of payloads) {
    await User.findOneAndUpdate(
      { email: payload.email.toLowerCase() },
      {
        $set: payload,
      },
      {
        upsert: true,
        new: true,
        runValidators: true,
        setDefaultsOnInsert: true,
      }
    );
  }

  console.log("HOD and Dean users created/updated successfully.");
  console.log(`HOD Email: ${hodEmail}`);
  console.log(`Dean Email: ${deanEmail}`);
  console.log(`Password: ${plainPassword}`);
}

upsertAdminUsers()
  .catch((error) => {
    console.error("Failed to seed admin users:", error.message);
    process.exitCode = 1;
  })
  .finally(async () => {
    try {
      await mongoose.disconnect();
    } catch (_) {
      // no-op
    }
  });

