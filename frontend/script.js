
let students = [];

const API_URL = "http://localhost:8080/students";
async function loadStudents() {
    try {
        const response = await fetch(API_URL);
console.log("GET response status:", response.status);
        if (!response.ok) {
            throw new Error("Failed to retrieve students");
        }

        students = await response.json();

        displayStudents();

        console.log("Students loaded from MySQL:", students);

    } catch (error) {
        console.error("Loading error:", error);
        alert("Unable to load students from database!");
    }
}

const form = document.getElementById("studentForm");
const table = document.getElementById("studentTable");
const submitButton = form.querySelector("button[type='submit']");


// Display students
function displayStudents(data = students) {
    table.innerHTML = "";

    data.forEach(student => {
        const row = document.createElement("tr");

        [
            student.rollNo,
            student.name,
            student.age,
            student.department,
            student.email,
            student.phone
        ].forEach(value => {
            const cell = document.createElement("td");
            cell.textContent = value;
            row.appendChild(cell);
        });

        const actionCell = document.createElement("td");

        //

        // Delete button
        const deleteButton = document.createElement("button");
        deleteButton.textContent = "Delete";
        deleteButton.style.marginLeft = "5px";

        deleteButton.addEventListener("click", async () => {

    const confirmed = confirm(
        "Are you sure you want to delete this student?"
    );

    if (!confirmed) return;

    try {
        const response = await fetch(
            `${API_URL}?rollNo=${student.rollNo}`,
            {
                method: "DELETE"
            }
        );

        const message = await response.text();

        if (!response.ok) {
            alert(message);
            return;
        }

        students = students.filter(
            s => s.rollNo !== student.rollNo
        );

        displayStudents();

        alert(message);

    } catch (error) {
        console.error(error);
        alert("Unable to delete student!");
    }
});
        

    
        actionCell.appendChild(deleteButton);
        row.appendChild(actionCell);

        table.appendChild(row);
    });

    document.getElementById("totalStudents").textContent =
        students.length;

    document.getElementById("newStudents").textContent =
        students.length;
}

// Reset form
function resetForm() {
    form.reset();
     

    document.getElementById("rollNo").disabled = false;

    submitButton.textContent = "Add Student";
    
}



// Add student to MySQL
form.addEventListener("submit", async function(event) {
    event.preventDefault();

    

    const student = {
        rollNo: Number(document.getElementById("rollNo").value),
        name: document.getElementById("name").value.trim(),
        age: Number(document.getElementById("age").value),
        department: document.getElementById("department").value,
        email: document.getElementById("email").value.trim(),
        phone: document.getElementById("phone").value.trim()
    };

    if (students.some(s => s.rollNo === student.rollNo)) {
        alert("Roll number already exists!");
        return;
    }

    const data = new URLSearchParams({
        0: String(student.rollNo),
        1: student.name,
        2: String(student.age),
        3: student.department,
        4: student.email,
        5: student.phone
    });

    try {
        const response = await fetch(API_URL, {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: data.toString()
        });

        const message = await response.text();

        if (!response.ok) {
            alert("Database Error: " + message);
            return;
        }

        students.push(student);

        alert(message);

        resetForm();
        displayStudents();

    } catch (error) {
        console.error("Connection Error:", error);
        alert("Unable to connect to Java server!");
    }
});

// Search students
document.getElementById("search").addEventListener("input", function() {
    const value = this.value.toLowerCase();

    const filtered = students.filter(student =>
        student.name.toLowerCase().includes(value) ||
        String(student.rollNo).includes(value)
    );

    displayStudents(filtered);
});

// Test backend connection
fetch(API_URL.replace("/students", ""))
    .then(response => response.text())
    .then(data => {
        console.log("Backend Response:", data);
    })
    .catch(error => {
        console.error("Backend Connection Failed:", error);
    });
    loadStudents();
