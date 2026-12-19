const canvas = document.getElementById("graph");

if (!(canvas instanceof HTMLCanvasElement)) {
    throw new Error("Canvas not found");
}

const ctx = canvas.getContext("2d");

if (ctx === null) {
    throw new Error("Canvas context not found");
}

const centerX = canvas.width / 2;
const centerY = canvas.height / 2;
const scale = 45;

const historyTable = document.getElementById("history-table");

if (!(historyTable instanceof HTMLTableElement)) {
    throw new Error("History table not found");
}

const drawGraph = () => {
    const selectedR = Array.from(rCheckboxes)
        .find(checkbox => checkbox.checked);

    const r = Number(selectedR?.value ?? "3");

    const radius = r * scale;
    const halfRadius = radius / 2;

    ctx.clearRect(0, 0, canvas.width, canvas.height);

    ctx.fillStyle = "#3295ef";

    ctx.beginPath();
    ctx.moveTo(centerX, centerY);
    ctx.lineTo(centerX - halfRadius, centerY);
    ctx.lineTo(centerX, centerY - halfRadius);
    ctx.closePath();
    ctx.fill();

    ctx.beginPath();
    ctx.moveTo(centerX, centerY);
    ctx.arc(centerX, centerY, halfRadius, -Math.PI / 2, 0);
    ctx.closePath();
    ctx.fill();

    ctx.fillRect(centerX, centerY, halfRadius, radius);

    ctx.strokeStyle = "#222222";
    ctx.fillStyle = "#222222";
    ctx.lineWidth = 1;

    ctx.beginPath();

    ctx.moveTo(20, centerY);
    ctx.lineTo(canvas.width - 20, centerY);

    ctx.moveTo(centerX, canvas.height - 20);
    ctx.lineTo(centerX, 20);

    ctx.moveTo(canvas.width - 30, centerY - 5);
    ctx.lineTo(canvas.width - 20, centerY);
    ctx.lineTo(canvas.width - 30, centerY + 5);

    ctx.moveTo(centerX - 5, 30);
    ctx.lineTo(centerX, 20);
    ctx.lineTo(centerX + 5, 30);

    ctx.stroke();

    ctx.font = "14px Arial";
    ctx.textAlign = "left";
    ctx.textBaseline = "alphabetic";

    ctx.fillText("X", canvas.width - 15, centerY - 10);
    ctx.fillText("Y", centerX + 10, 20);
    ctx.fillText("0", centerX - 15, centerY + 15);

    const marks = [
        { offset: -radius, label: "-R" },
        { offset: -halfRadius, label: "-R/2" },
        { offset: halfRadius, label: "R/2" },
        { offset: radius, label: "R" }
    ];

    ctx.font = "12px Arial";

    marks.forEach(mark => {
        const x = centerX + mark.offset;
        const y = centerY - mark.offset;

        ctx.beginPath();

        ctx.moveTo(x, centerY - 4);
        ctx.lineTo(x, centerY + 4);

        ctx.moveTo(centerX - 4, y);
        ctx.lineTo(centerX + 4, y);

        ctx.stroke();

        ctx.textAlign = "center";
        ctx.fillText(mark.label, x, centerY - 9);

        ctx.textAlign = "left";
        ctx.fillText(mark.label, centerX + 9, y + 4);
    });

    ctx.textAlign = "left";

    if (selectedR === undefined) {
        ctx.fillText("Выберите R (предпросмотр)", 15, 20);
    } else {
        ctx.fillText(`Область для R = ${r}`, 15, 20);
    }

    const rows = Array.from(historyTable.rows).slice(1);

    rows.forEach(row => {
        const x = Number(row.cells[0].textContent);
        const y = Number(row.cells[1].textContent);
        const pointR = Number(row.cells[2].textContent);
        const hit = row.cells[3].textContent?.trim() === "Попадание";

        if (pointR !== r) {
            return;
        }

        const pixelX = centerX + x * scale;
        const pixelY = centerY - y * scale;

        ctx.fillStyle = hit ? "#16a34a" : "#dc2626";

        ctx.beginPath();
        ctx.arc(pixelX, pixelY, 5, 0, 2 * Math.PI);
        ctx.fill();
    });
};



/** @type {NodeListOf<HTMLButtonElement>} */
const yButtons = document.querySelectorAll(".y-button");

const yInput = document.getElementById("y");
if (!(yInput instanceof HTMLInputElement)) {
    throw new Error("Y input not found");
} 

yButtons.forEach(button => {
    button.addEventListener("click", () => {
        yButtons.forEach(otherButton => {
            otherButton.classList.remove("selected");
        });

        button.classList.add("selected");
        yInput.value = button.value;
    });
});


/** @type {NodeListOf<HTMLInputElement>} */
const rCheckboxes = document.querySelectorAll(".r-checkbox");

rCheckboxes.forEach(rCheckbox => {
    rCheckbox.addEventListener("change", () => {
        drawGraph();
    });
});


const form = document.getElementById("point-form");
const xInput = document.getElementById("x");
const errorMessage = document.getElementById("error-message");

if (!(form instanceof HTMLFormElement)) {
    throw new Error("Form not found");
}
if (!(xInput instanceof HTMLInputElement)) {
    throw new Error("X input not found");
}
if (!(errorMessage instanceof HTMLDivElement)) {
    throw new Error("Error message element not found");
}

/** @param {string} value */
function isValidX(value) {
    const pattern = /^[+-]?\d+(\.\d+)?$/;

    if (!pattern.test(value)) {
        return false;
    }

    const isNegative = value.startsWith("-");
    const integerPart = BigInt(value.replace(/^[+-]/, "").split(".")[0]);

    return isNegative ? integerPart < 3n : integerPart < 5n;
}

form.addEventListener("submit", (event) => {
    errorMessage.textContent = "";

    if (yInput.value === "") {
        event.preventDefault();

        errorMessage.textContent = "Выберите Y";
        return;
    }

    const selectedR = document.querySelector(".r-checkbox:checked");
    if (selectedR === null) {
        event.preventDefault();

        errorMessage.textContent = "Выберите R";
        return;
    }

    xInput.value = xInput.value.trim().replace(",", ".");

    if (!isValidX(xInput.value)) {
        event.preventDefault();

        errorMessage.textContent = "Введите число X в интервале (-3; 5)";
        return;
    }
});



canvas.addEventListener("click", async (event) => {
    errorMessage.textContent = "";

    const selectedRs = Array.from(rCheckboxes)
        .filter(checkbox => checkbox.checked);

    if (selectedRs.length === 0) {
        errorMessage.textContent = "Выберите R";
        return;
    }

    const pixelX = event.offsetX * canvas.width / canvas.clientWidth;
    const pixelY = event.offsetY * canvas.height / canvas.clientHeight;

    const x = (pixelX - centerX) / scale;
    const y = (centerY - pixelY) / scale;

    if (x <= -3 || x >= 5 || y < -5 || y > 3) {
        errorMessage.textContent = "Точка вне допустимого диапазона";
        return;
    }

    const params = new URLSearchParams({
        x: x.toString(),
        y: y.toString(),
        source: "graph"
    });

    selectedRs.forEach(checkbox => {
        params.append("r", checkbox.value);
    });

    try {
        const response = await fetch(`${form.action}?${params.toString()}`);

        if (!response.ok) {
            const type = response.headers.get("Content-Type") ?? "";
            errorMessage.textContent = response.status === 400 && type.startsWith("text/plain")
                ? await response.text()
                : "Не удалось обработать запрос. Попробуйте ещё раз.";
            return;
        }

        const html = await response.text();

        const documentResult = new DOMParser()
            .parseFromString(html, "text/html");

        const resultRows = Array.from(
            documentResult.querySelectorAll("table tr")
        ).slice(1);

        if (resultRows.length === 0) {
            errorMessage.textContent = "Не удалось получить результаты";
            return;
        }

        resultRows.forEach(row => {
            historyTable.tBodies[0].append(row);
        });

        drawGraph();

    } catch (error) {
        errorMessage.textContent = "Не удалось обработать запрос";
        console.error(error);
    }
});

drawGraph();
