const organizeButton = document.getElementById("organizeButton");
const stopOrganizeButton = document.getElementById("stopOrganizeButton");
const sorterTimer = document.getElementById("sorterTimer");
const sorterResult = document.getElementById("sorterResult");
const sorterFiles = document.getElementById("sorterFiles");

let activeSorterTaskId = null;
let stopSorterWasRequested = false;

organizeButton.addEventListener("click", async () => {
    const path = document.getElementById("sorterfolderPath").value.trim();
    const startedAt = performance.now();

    sorterTimer.textContent = "Duration: 0.00 seconds";

    if (!path) {
        sorterResult.textContent = "Please enter a folder path.";
        return;
    }

    const taskId = crypto.randomUUID();
    activeSorterTaskId = taskId;
    stopSorterWasRequested = false;
    organizeButton.hidden = true;
    stopOrganizeButton.hidden = false;
    stopOrganizeButton.disabled = false;
    sorterResult.textContent = "";
    sorterFiles.replaceChildren();

    const timerInterval = window.setInterval(() => {
        sorterTimer.textContent =
            `Duration: ${((performance.now() - startedAt) / 1000).toFixed(2)} seconds`;
    }, 100);

    try {
        const taskQuery = new URLSearchParams({ taskId });
        const startResponse = await fetch(
            `api/files/start?${taskQuery}`,
            { method: "POST" }
        );

        if (!startResponse.ok) {
            throw new Error(await startResponse.text());
        }

        const dataFormat = document.getElementById("sorterDataFormat").value.trim();

        if (!dataFormat) {
            sorterResult.textContent = "Please enter a date format.";
            return;
        }

        const sorterQuery = new URLSearchParams({ folderPath: path, taskId, dataFormat });

        const response = await fetch(
            `api/files/sorter?${sorterQuery}`,
            { method: "POST" }
        );

        if (!response.ok) {
            sorterResult.textContent = `Error. please check the path and server logs for more details.`;
            return;
        }

        const names = await response.json();
        sorterResult.textContent =
            `${names.length} file(s) organized${stopSorterWasRequested ? " (stopped early)" : ""}`;

        names.forEach(name => {
            const item = document.createElement("li");
            item.textContent = name;
            sorterFiles.appendChild(item);
        });
    } catch (error) {
        sorterResult.textContent = `Request failed. Please check the path and server logs for more details.`;
    } finally {
        window.clearInterval(timerInterval);
        sorterTimer.textContent =
            `Duration: ${((performance.now() - startedAt) / 1000).toFixed(2)} seconds`;
        activeSorterTaskId = null;
        stopOrganizeButton.hidden = true;
        organizeButton.hidden = false;
    }
});

stopOrganizeButton.addEventListener("click", async () => {
    if (!activeSorterTaskId) return;

    stopOrganizeButton.disabled = true;

    try {
        const query = new URLSearchParams({ taskId: activeSorterTaskId });
        const response = await fetch(
            `api/files/stop?${query}`,
            { method: "POST" }
        );

        if (!response.ok) {
            throw new Error(await response.text());
        }

        stopSorterWasRequested = true;
        sorterResult.textContent = "Stop requested …";
    } catch (error) {
        sorterResult.textContent = `Stop request failed: Please check the path and server logs for more details.`;
    } finally {
        if (activeSorterTaskId) {
            stopOrganizeButton.disabled = false;
        }
    }
});