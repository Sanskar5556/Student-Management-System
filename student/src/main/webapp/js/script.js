
const API_URL = "api/students";

// HTML elements
const studentTableBody = document.getElementById("student-table-body");

const totalStudents = document.getElementById("total-students");
const computerStudents = document.getElementById("computer-students");
const itStudents = document.getElementById("it-students");
const otherStudents = document.getElementById("other-students");
const otherCourseNote = document.getElementById("other-course-note");

const searchInput = document.getElementById("student-search");
const courseFilter = document.getElementById("course-filter");
const tableCount = document.getElementById("table-count");
const currentDate = document.getElementById("current-date");

const studentForm = document.getElementById("student-form-element");
const firstNameInput = document.getElementById("first-name");
const lastNameInput = document.getElementById("last-name");
const emailInput = document.getElementById("email");
const phoneInput = document.getElementById("phone");
const courseInput = document.getElementById("student-course");
const yearInput = document.getElementById("academic-year");

const formTitle = document.getElementById("form-title");
const submitButton = document.getElementById("submit-student");

// Store students
let allStudents = [];

// Store ID when editing
let editingStudentId = null;


// Page initialization
document.addEventListener("DOMContentLoaded", function () {
    loadStudents();
    displayCurrentDate();
});


// GET: Load all students
async function loadStudents() {

    try {

        const response = await fetch(API_URL);

        if (!response.ok) {
            throw new Error("Unable to fetch students");
        }

        allStudents = await response.json();

        displayStudents(allStudents);
        updateStatistics(allStudents);
        updateCourseFilter(allStudents);

    } catch (error) {

        console.error(error);

        studentTableBody.innerHTML =
            "<tr><td colspan='8'>Unable to load students.</td></tr>";

        tableCount.textContent = "Unable to load records.";

    }
}


// Display students
function displayStudents(students) {

    studentTableBody.innerHTML = "";

    if (students.length === 0) {

        studentTableBody.innerHTML =
            "<tr><td colspan='8'>No students found.</td></tr>";

        updateTableCount(0);
        return;
    }

    students.forEach(student => {

        const row = document.createElement("tr");

        function createCell(value, className = "") {
            const cell = document.createElement("td");
            cell.textContent = value ?? "";
            cell.className = className;
            return cell;
        }

        row.appendChild(createCell("STU-" + student.studentId, "student-id"));

        const firstNameCell = createCell("", "");
        const nameSpan = document.createElement("span");
        nameSpan.className = "student-name";
        nameSpan.textContent = student.firstName;
        firstNameCell.appendChild(nameSpan);
        row.appendChild(firstNameCell);

        row.appendChild(createCell(student.lastName));
        row.appendChild(createCell(student.email, "email-cell"));
        row.appendChild(createCell(student.phone));

        const courseCell = createCell("");
        const courseSpan = document.createElement("span");

        courseSpan.className = "course-pill";
        courseSpan.textContent = student.course;

        if (student.course === "Computer Engineering") {
            courseSpan.classList.add("course-blue");
        } else if (student.course === "Information Technology") {
            courseSpan.classList.add("course-teal");
        } else {
            courseSpan.classList.add("course-violet");
        }

        courseCell.appendChild(courseSpan);
        row.appendChild(courseCell);

        row.appendChild(createCell("Year " + student.academicYear));

        // Action buttons
        const actionsCell = createCell("", "actions-cell");

        const editButton = document.createElement("button");
        editButton.type = "button";
        editButton.className = "action-button edit-button";
        editButton.textContent = "Edit";
        editButton.dataset.id = student.studentId;

        const deleteButton = document.createElement("button");
        deleteButton.type = "button";
        deleteButton.className = "action-button delete-button";
        deleteButton.textContent = "Delete";
        deleteButton.dataset.id = student.studentId;

        actionsCell.appendChild(editButton);
        actionsCell.appendChild(deleteButton);

        row.appendChild(actionsCell);

        studentTableBody.appendChild(row);

    });

    updateTableCount(students.length);
}


// Update dashboard statistics
function updateStatistics(students) {

    const total = students.length;

    const computerCount = students.filter(
        student => student.course === "Computer Engineering"
    ).length;

    const itCount = students.filter(
        student => student.course === "Information Technology"
    ).length;

    const otherCount = total - computerCount - itCount;

    const uniqueCourses = new Set(
        students.map(student => student.course)
    );

    const otherCourses = [...uniqueCourses].filter(
        course =>
            course !== "Computer Engineering" &&
            course !== "Information Technology"
    );

    totalStudents.textContent = total;
    computerStudents.textContent = computerCount;
    itStudents.textContent = itCount;
    otherStudents.textContent = otherCount;

    otherCourseNote.textContent =
        otherCourses.length + " other course(s)";
}


// Generate course filter
function updateCourseFilter(students) {

    const selectedCourse = courseFilter.value;

    const courses = [...new Set(
        students.map(student => student.course)
    )].sort();

    courseFilter.innerHTML = "";

    const allOption = document.createElement("option");
    allOption.value = "";
    allOption.textContent = "All courses";

    courseFilter.appendChild(allOption);

    courses.forEach(course => {

        const option = document.createElement("option");
        option.value = course;
        option.textContent = course;

        courseFilter.appendChild(option);

    });

    // Preserve selected filter if it still exists
    if (courses.includes(selectedCourse)) {
        courseFilter.value = selectedCourse;
    }
}


// Search and filter
function filterStudents() {

    const searchValue = searchInput.value.toLowerCase().trim();
    const selectedCourse = courseFilter.value;

    const filteredStudents = allStudents.filter(student => {

        const fullName =
            (student.firstName + " " + student.lastName).toLowerCase();

        const email = (student.email || "").toLowerCase();

        const matchesSearch =
            fullName.includes(searchValue) ||
            email.includes(searchValue);

        const matchesCourse =
            selectedCourse === "" ||
            student.course === selectedCourse;

        return matchesSearch && matchesCourse;

    });

    displayStudents(filteredStudents);
}


// Update table count
function updateTableCount(displayedCount) {

    tableCount.textContent =
        "Showing " + displayedCount +
        " of " + allStudents.length + " students";
}


// Display date
function displayCurrentDate() {

    const today = new Date();

    currentDate.textContent = today.toLocaleDateString("en-IN", {
        weekday: "long",
        year: "numeric",
        month: "long",
        day: "numeric"
    });
}


// POST / PUT: Submit student form
studentForm.addEventListener("submit", async function (event) {

    event.preventDefault();

    const student = {

        firstName: firstNameInput.value.trim(),
        lastName: lastNameInput.value.trim(),
        email: emailInput.value.trim(),
        phone: phoneInput.value.trim(),
        course: courseInput.value,
        academicYear: Number(yearInput.value)

    };

    const isEditing = editingStudentId !== null;

    const url = isEditing
        ? API_URL + "/" + editingStudentId
        : API_URL;

    const method = isEditing ? "PUT" : "POST";

    try {

        const response = await fetch(url, {

            method: method,

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify(student)

        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Operation failed");
        }

        alert(result.message);

        studentForm.reset();

        editingStudentId = null;
        setFormMode(false);

        await loadStudents();

        document.getElementById("dashboard").scrollIntoView({
            behavior: "smooth"
        });

    } catch (error) {

        console.error(error);
        alert(error.message);

    }

});


// Edit student
function editStudent(studentId) {

    const student = allStudents.find(
        item => item.studentId === studentId
    );

    if (!student) {
        alert("Student not found.");
        return;
    }

    editingStudentId = studentId;

    firstNameInput.value = student.firstName;
    lastNameInput.value = student.lastName;
    emailInput.value = student.email;
    phoneInput.value = student.phone || "";
    courseInput.value = student.course;
    yearInput.value = student.academicYear;

    setFormMode(true);

    document.getElementById("student-form").scrollIntoView({
        behavior: "smooth"
    });
}


// Change form heading and button
function setFormMode(isEditing) {

    formTitle.textContent = isEditing
        ? "Edit student"
        : "Add student";

    submitButton.innerHTML = isEditing
        ? "Update student →"
        : "Save student →";
}


// DELETE: Delete student
async function deleteStudent(studentId) {

    const confirmed = confirm(
        "Are you sure you want to delete this student?"
    );

    if (!confirmed) {
        return;
    }

    try {

        const response = await fetch(
            API_URL + "/" + studentId,
            {
                method: "DELETE"
            }
        );

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Unable to delete student");
        }

        alert(result.message);

        await loadStudents();

    } catch (error) {

        console.error(error);
        alert(error.message);

    }
}


// Handle Edit and Delete button clicks
studentTableBody.addEventListener("click", function (event) {

    const button = event.target.closest("button");

    if (!button) {
        return;
    }

    const studentId = Number(button.dataset.id);

    if (button.classList.contains("edit-button")) {
        editStudent(studentId);
    }

    if (button.classList.contains("delete-button")) {
        deleteStudent(studentId);
    }

});


// Cancel/reset form
studentForm.addEventListener("reset", function () {

    editingStudentId = null;
    setFormMode(false);

});


// Search event
searchInput.addEventListener("input", filterStudents);


// Course filter event
courseFilter.addEventListener("change", filterStudents);
