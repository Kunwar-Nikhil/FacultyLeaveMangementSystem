const LeaveType = require("../models/leaveType");

const DEFAULT_LEAVE_TYPES = [
  {
    name: "Casual Leave",
    description: "Short personal leave for planned or urgent matters.",
    maxDays: 12,
    requiresAttachment: false,
  },
  {
    name: "Sick Leave",
    description: "Medical leave for illness or recovery.",
    maxDays: 10,
    requiresAttachment: true,
  },
  {
    name: "Earned Leave",
    description: "Long planned leave accrued during service.",
    maxDays: 15,
    requiresAttachment: false,
  },
];

const ensureDefaultLeaveTypes = async () => {
  const currentCount = await LeaveType.countDocuments();
  if (currentCount > 0) return;

  await LeaveType.insertMany(DEFAULT_LEAVE_TYPES);
  console.log(`Seeded ${DEFAULT_LEAVE_TYPES.length} default leave types`);
};

module.exports = ensureDefaultLeaveTypes;
