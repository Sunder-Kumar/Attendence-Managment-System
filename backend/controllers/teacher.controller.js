const Student = require('../models/student.model');
const Attendance = require('../models/attendance.model');

/**
 * Creates a new student.
 * @param {object} req 
 * @param {object} res 
 */
const createStudent = async (req, res) => {
  const { name, roll_no, class_name, password } = req.body;
  const teacher_id = req.user.id;

  if (!name || !roll_no || !class_name || !password) {
    return res.status(400).json({ message: 'Please provide all required fields: name, roll_no, class_name, password' });
  }

  try {
    const existingStudent = await Student.findByRollNoAndTeacherIdAndClassName(roll_no, teacher_id, class_name);
    if (existingStudent) {
      return res.status(409).json({ message: `Student with roll number ${roll_no} already exists in class ${class_name}.` });
    }

    const newStudent = await Student.create({ name, roll_no, class_name, password, teacher_id });
    res.status(201).json({ message: 'Student created successfully', student: newStudent });
  } catch (error) {
    console.error('Error creating student:', error);
    res.status(500).json({ message: 'Server error while creating student' });
  }
};

/**
 * @param {object} req 
 * @param {object} res
 */
const updateStudent = async (req, res) => {
  const { id } = req.params;
  const { name, roll_no, class_name } = req.body;
  const teacher_id = req.user.id;

  if (!name || !roll_no || !class_name) {
    return res.status(400).json({ message: 'Please provide all required fields: name, roll_no, class_name' });
  }

  try {
    // Ensure the student belongs to this teacher and class
    const studentExists = await Student.findByIdAndTeacherIdAndClassName(id, teacher_id, class_name);
    if (!studentExists) {
      return res.status(404).json({ message: `Student with ID ${id} not found in class ${class_name} for this teacher.` });
    }

    const updatedStudent = await Student.update(id, { name, roll_no, class_name });
    if (!updatedStudent) {
      // This should ideally not happen if studentExists is true
      return res.status(404).json({ message: `Student with ID ${id} not found.` });
    }
    res.status(200).json({ message: 'Student updated successfully', student: updatedStudent });
  } catch (error) {
    console.error(`Error updating student [${id}]:`, error);
    res.status(500).json({ message: 'Server error while updating student' });
  }
};

/**
 * Deletes a student.
 * @param {object} req 
 * @param {object} res
 */
const deleteStudent = async (req, res) => {
  const { id } = req.params;
  const teacher_id = req.user.id;
  const { class_name } = req.query; 

  if (!class_name) {
    return res.status(400).json({ message: 'Class name is required to delete a student.' });
  }

  try {
    // Ensure the student belongs to this teacher and class before deleting
    const studentExists = await Student.findByIdAndTeacherIdAndClassName(id, teacher_id, class_name);
    if (!studentExists) {
      return res.status(404).json({ message: `Student with ID ${id} not found in class ${class_name} for this teacher.` });
    }

    const deletedStudent = await Student.remove(id);
    if (!deletedStudent) {
      return res.status(404).json({ message: `Student with ID ${id} not found.` });
    }
    res.status(200).json({ message: `Student '${deletedStudent.name}' deleted successfully.` });
  } catch (error) {
    console.error(`Error deleting student [${id}]:`, error);
    res.status(500).json({ message: 'Server error while deleting student' });
  }
};

/**
 * Records attendance for one or more students.
 * Expects an array of attendance records in the request body.
 * @param {object} req - The Express request object.
 * @param {object} res - The Express response object.
 */
const takeAttendance = async (req, res) => {
  const attendanceData = req.body.attendance; // Expects a structure like { "attendance": [...] }
  const teacher_id = req.user.id;
  const { class_name } = req.body; // Expecting class_name in the body for context

  // Basic validation
  if (!Array.isArray(attendanceData) || attendanceData.length === 0) {
    return res.status(400).json({ message: 'Request body must be a JSON object with a non-empty "attendance" array.' });
  }
  if (!class_name) {
    return res.status(400).json({ message: 'Class name is required to record attendance.' });
  }

  // Further validate each record and ensure students belong to the teacher and class
  for (const record of attendanceData) {
    if (!record.student_id || !record.date || !record.status) {
      return res.status(400).json({ message: 'Each attendance record must include student_id, date, and status.' });
    }
    // Optional: Add a check here to ensure student_id is valid for teacher_id and class_name
    // This would require a new Student model function like Student.findByIdAndTeacherIdAndClassName
  }

  try {
    const result = await Attendance.upsert(attendanceData, teacher_id, class_name); // Pass teacher_id and class_name for context
    res.status(201).json({ message: 'Attendance recorded successfully', records: result });
  } catch (error) {
    console.error('Error taking attendance:', error);
    res.status(500).json({ message: 'Server error while recording attendance' });
  }
};

/**
 * Fetches all students for a given teacher and optionally a class.
 * @param {object} req - The Express request object.
 * @param {object} res - The Express response object.
 */
const getAllStudents = async (req, res) => {
    try {
        const teacher_id = req.user.id; // Get teacher ID from authenticated user
        const { class_name } = req.query; // Optional class_name filter

        let students;
        if (class_name) {
            students = await Student.findByTeacherIdAndClassName(teacher_id, class_name);
        } else {
            // This case might not be needed if we always expect a class selection
            students = await Student.findByTeacherId(teacher_id);
        }
        res.status(200).json(students);
    } catch (error) {
        console.error('Error fetching students for teacher:', error);
        res.status(500).json({ message: 'Server error while fetching students' });
    }
};

/**
 * Fetches the attendance status for all of a teacher's students on a specific date and class.
 * @param {object} req 
 * @param {object} res
 */
const getAttendanceByDate = async (req, res) => {
    const { date, class_name } = req.query;
    const teacher_id = req.user.id;

    if (!date || !class_name) {
        return res.status(400).json({ message: 'Date and class name query parameters are required.' });
    }

    try {
        // 1. Get all students for the teacher and class
        const students = await Student.findByTeacherIdAndClassName(teacher_id, class_name);
        if (students.length === 0) {
            return res.status(200).json([]);
        }

        // 2. Get all attendance records for those students on that date
        const studentIds = students.map(s => s.id);
        const attendanceRecords = await Attendance.findForStudentsByDate(studentIds, date);

        // 3. Create a map of student_id -> status for easy lookup
        const attendanceMap = new Map();
        attendanceRecords.forEach(r => {
            attendanceMap.set(r.student_id, r.status);
        });

        // 4. Merge the two lists
        const response = students.map(student => ({
            id: student.id,
            name: student.name,
            roll_no: student.roll_no,
            class_name: student.class_name,
            status: attendanceMap.get(student.id) || 'Not Marked', // Default to 'Not Marked'
        }));

        res.status(200).json(response);

    } catch (error) {
        console.error(`Error fetching attendance for date [${date}] and class [${class_name}]:`, error);
        res.status(500).json({ message: 'Server error while fetching attendance' });
    }
};

/**
 * Fetches all distinct class names for a given teacher.
 * @param {object} req
 * @param {object} res
 */
const getClasses = async (req, res) => {
    try {
        const teacher_id = req.user.id;
        const classes = await Student.findClassesByTeacherId(teacher_id);
        res.status(200).json(classes);
    } catch (error) {
        console.error('Error fetching classes for teacher:', error);
        res.status(500).json({ message: 'Server error while fetching classes' });
    }
};

module.exports = {
  createStudent,
  updateStudent,
  deleteStudent,
  takeAttendance,
  getAllStudents,
  getAttendanceByDate,
  getClasses,
};
