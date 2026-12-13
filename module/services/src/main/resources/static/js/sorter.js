/** Button that starts the file-sorting operation. */
const organizeButton = document.getElementById("organizeButton");
/** Button that requests stopping the active sorting operation. */
const stopOrganizeButton = document.getElementById("stopOrganizeButton");
/** Element that displays the sorting duration. */
const sorterTimer = document.getElementById("sorterTimer");
/** Element that displays sorting status and results. */
const sorterResult = document.getElementById("sorterResult");
/** List element that displays the names of sorted files. */
const sorterFiles = document.getElementById("sorterFiles");

let activeSorterTaskId = null;
let stopSorterWasRequested = false;

/**
 * Starts sorting files and displays progress and results.
 */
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
            sorterResult.textContent = `Error. please check the path and server logs for more details.`;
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

/**
 * Sends a stop request for the active sorting task.
 */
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
            sorterResult.textContent = `Error. please check the path and server logs for more details.`;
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