const findDuplicatesButton = document.getElementById("findDuplicatesButton");
const stopFindDuplicatesButton = document.getElementById("stopFindDuplicatesButton");
const findDuplicatesTimer = document.getElementById("findDuplicatesTimer");
const findDuplicatesResult = document.getElementById("findDuplicatesResult");
const findDuplicatesFiles = document.getElementById("findDuplicatesFiles");

let activeFindDuplicatesTaskId = null;
let stopFindDuplicatesWasRequested = false;

findDuplicatesButton.addEventListener("click", async () => {
    const path = document.getElementById("findDuplicatesfolderPath").value.trim();
    const startedAt = performance.now();

    findDuplicatesTimer.textContent = "Duration: 0.00 seconds";

    if (!path) {
        findDuplicatesResult.textContent = "Please enter a folder path.";
        return;
    }

    const taskId = crypto.randomUUID();
    activeFindDuplicatesTaskId = taskId;
    stopFindDuplicatesWasRequested = false;
    findDuplicatesButton.hidden = true;
    stopFindDuplicatesButton.hidden = false;
    stopFindDuplicatesButton.disabled = false;
    findDuplicatesResult.textContent = "";
    findDuplicatesFiles.replaceChildren();

    const timerInterval = window.setInterval(() => {
        findDuplicatesTimer.textContent =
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

        const findDuplicatesQuery = new URLSearchParams({ folderPath: path, taskId });
        const response = await fetch(
            `api/files/findDuplicates?${findDuplicatesQuery}`,
            { method: "POST" }
        );

        if (!response.ok) {
            findDuplicatesResult.textContent =
                "Error. Please check the path and server logs for more details.";
            return;
        }

        const names = await response.json();

        duplicateFolderPath = path;
        foundDuplicatesCount = names.length;
        deleteDuplicatesButton.hidden = names.length === 0;
        cancelDuplicateDeletionButton.hidden = names.length === 0;

        findDuplicatesResult.textContent =
            `${names.length} file(s) found${stopFindDuplicatesWasRequested ? " (stopped early)" : ""}`;

        names.forEach(name => {
            const item = document.createElement("li");
            item.textContent = name;
            findDuplicatesFiles.appendChild(item);
        });
    } catch (error) {
        findDuplicatesResult.textContent = `Request failed. Please check the path and server logs for more details.`;
    } finally {
        window.clearInterval(timerInterval);
        findDuplicatesTimer.textContent =
            `Duration: ${((performance.now() - startedAt) / 1000).toFixed(2)} seconds`;
        activeFindDuplicatesTaskId = null;
        stopFindDuplicatesButton.hidden = true;
        findDuplicatesButton.hidden = false;
    }
});

stopFindDuplicatesButton.addEventListener("click", async () => {
    if (!activeFindDuplicatesTaskId) return;

    stopFindDuplicatesButton.disabled = true;

    try {
        const query = new URLSearchParams({ taskId: activeFindDuplicatesTaskId });
        const response = await fetch(
            `api/files/stop?${query}`,
            { method: "POST" }
        );

        if (!response.ok) {
            throw new Error(await response.text());
        }

        stopFindDuplicatesWasRequested = true;
        findDuplicatesResult.textContent = "Stop requested …";
    } catch (error) {
        findDuplicatesResult.textContent = `Stop request failed: Please check the path and server logs for more details.`;
    } finally {
        if (activeFindDuplicatesTaskId) {
            stopFindDuplicatesButton.disabled = false;
        }
    }
});

const deleteDuplicatesButton = document.getElementById("deleteDuplicatesButton");
const cancelDuplicateDeletionButton = document.getElementById("cancelDuplicateDeletionButton");

let duplicateFolderPath = "";
let foundDuplicatesCount = 0;

cancelDuplicateDeletionButton.addEventListener("click", () => {
    deleteDuplicatesButton.hidden = true;
    cancelDuplicateDeletionButton.hidden = true;
    findDuplicatesResult.textContent =
        `Cancelled. No files were deleted. ${foundDuplicatesCount} duplicate file(s) found.`;
});

deleteDuplicatesButton.addEventListener("click", async () => {
    const confirmed = window.confirm(
        `Are you sure you want to delete ${foundDuplicatesCount} duplicate files?`
    );
    if (!confirmed) return;

    deleteDuplicatesButton.hidden = true;
    cancelDuplicateDeletionButton.hidden = true;
    findDuplicatesResult.textContent = "Deleting duplicates...";

    const taskId = crypto.randomUUID();

    try {
        const startQuery = new URLSearchParams({ taskId });
        const startResponse = await fetch(
            `api/files/start?${startQuery}`,
            { method: "POST" }
        );
        if (!startResponse.ok) throw new Error(await startResponse.text());

        const query = new URLSearchParams({
            folderPath: duplicateFolderPath,
            taskId
        });

        const response = await fetch(
            `api/files/deleteDuplicates?${query}`,
            { method: "POST" }
        );
        if (!response.ok) throw new Error(await response.text());

        const deletedFiles = await response.json();

        findDuplicatesFiles.replaceChildren();

        deleteDuplicatesButton.hidden = true;
        cancelDuplicateDeletionButton.hidden = true;

        deletedFiles.forEach(file => {
            const item = document.createElement("li");
            item.textContent = file;
            findDuplicatesFiles.appendChild(item);
        });

        findDuplicatesResult.textContent =
            `${deletedFiles.length} file(s) deleted successfully.`;
    } catch (error) {
        findDuplicatesResult.textContent =
            "Deletion failed. Please check the path and server logs.";
    }
});
