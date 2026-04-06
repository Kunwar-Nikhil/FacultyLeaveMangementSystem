const Department = require("../models/department");

const DEFAULT_DEPARTMENTS = [
  { name: "Computer Science and Engineering", code: "CSE" },
  { name: "Information Technology", code: "IT" },
  { name: "Electronics and Communication Engineering", code: "ECE" },
];

const ensureDefaultDepartments = async () => {
  const existing = await Department.find({}, { code: 1, _id: 0 });
  const existingCodes = new Set(existing.map((dept) => (dept.code || "").toUpperCase()));

  const missingDepartments = DEFAULT_DEPARTMENTS.filter(
    (dept) => !existingCodes.has(dept.code),
  );

  if (missingDepartments.length === 0) return;

  await Department.insertMany(missingDepartments, { ordered: false });
  console.log(`Seeded ${missingDepartments.length} default departments`);
};

module.exports = ensureDefaultDepartments;

