// Define urlParams to access studentId
const urlParams = new URLSearchParams(window.location.search);

// Retrieve studentId
const studentId = urlParams.get("studentId");

// Creates loadTimetable function
async function loadTimetable(studentId) {

    // Request the student's timetable from Ktor
    const response = await fetch(`/api/timetable/${studentId}`);

    // Check response
    if (!response.ok) {
        throw new Error("Failed to retrieve timetable: Student may not exist");
    }

    // Convert the JSON response into JavaScript data
    const lessons = await response.json();

    // Find the timetable body in the HTML
    const tbody = document.getElementById("timetable-body");

    // Match columns to days
    const dayColumns = {
        "Monday": 1,
        "Tuesday": 2,
        "Wednesday": 3,
        "Thursday": 4,
        "Friday": 5
    };

    // Remove existing column data
    for (const row of tbody.rows) {
        for (let i = 1; i < row.cells.length; i++) {
            row.cells[i].replaceChildren();
        }
    }

    // forEach lesson given by backend, edit table
    lessons.forEach(lesson => {

        // Access column by day
        const columnIndex = dayColumns[lesson.day];

        // Obtain time from data by taking the first two digits
        const startHour = Number(lesson.startTime.slice(0, 2));
        const endHour = Number(lesson.endTime.slice(0, 2));

        // Find the duration of the lesson
        const duration = endHour - startHour;

        // Find rowIndex by subtracting 9 from the start
        const rowIndex = startHour - 9;

        // Finds the correct cell in timetable-body
        const cell = tbody.rows[rowIndex]?.cells[columnIndex];

        // Allows the lesson to span multiple rows
        cell.rowSpan = duration;

        // Deletes all the surplus cells
        for (let i = 1; i < duration; i++) {
            tbody.rows[rowIndex + i].deleteCell(columnIndex);
        }

        // Create elements to insert into table
        const moduleCode = document.createElement("strong");
        moduleCode.textContent = lesson.moduleCode;

        const moduleName = document.createElement("div");
        moduleName.textContent = lesson.moduleName;

        const lessonTime = document.createElement("div");
        lessonTime.textContent = `${lesson.startTime} - ${lesson.endTime}`;

        const room = document.createElement("div");
        room.textContent = `Room ${lesson.room}`;

        // Inserts elements
        cell.append(moduleCode, moduleName, lessonTime, room);
    });
}

// Loads timetable for studentId
loadTimetable(studentId);