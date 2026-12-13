const flattenButton = document.getElementById("flattenButton");
const stopFlattenButton = document.getElementById("stopFlattenButton");
const flattenTimer = document.getElementById("flattenTimer");
const flattenResult = document.getElementById("flattenResult");
const flattenFiles = document.getElementById("flattenFiles");

let activeFlattenTaskId = null;
let stopFlattenWasRequested = false;

flattenButton.addEventListener("click", async () => {
    const path = document.getElementById("flattenfolderPath").value.trim();
    const startedAt = performance.now();

    flattenTimer.textContent = "Duration: 0.00 seconds";

    if (!path) {
        flattenResult.textContent = "Please enter a folder path.";
        return;
    }

    const taskId = crypto.randomUUID();
    activeFlattenTaskId = taskId;
    stopFlattenWasRequested = false;
    flattenButton.hidden = true;
    stopFlattenButton.hidden = false;
    stopFlattenButton.disabled = false;
    flattenResult.textContent = "";
    flattenFiles.replaceChildren();

    const timerInterval = window.setInterval(() => {
        flattenTimer.textContent =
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

        const flattenQuery = new URLSearchParams({ folderPath: path, taskId });
        const response = await fetch(
            `api/files/flatten?${flattenQuery}`,
            { method: "POST" }
        );

        if (!response.ok) {
            flattenResult.textContent =
                "Error. Please check the path and server logs for more details.";
            return;
        }

        const names = await response.json();
        flattenResult.textContent =
            `${names.length} file(s) flattened${stopFlattenWasRequested ? " (stopped early)" : ""}`;

        names.forEach(name => {
            const item = document.createElement("li");
            item.textContent = name;
            flattenFiles.appendChild(item);
        });
    } catch (error) {
        flattenResult.textContent = `Request failed. Please check the path and server logs for more details.`;
    } finally {
        window.clearInterval(timerInterval);
        flattenTimer.textContent =
            `Duration: ${((performance.now() - startedAt) / 1000).toFixed(2)} seconds`;
        activeFlattenTaskId = null;
        stopFlattenButton.hidden = true;
        stopFlattenButton.disabled = false;
        flattenButton.hidden = false;
    }
});

stopFlattenButton.addEventListener("click", async () => {
    if (!activeFlattenTaskId) return;

    stopFlattenButton.disabled = true;

    try {
        const query = new URLSearchParams({ taskId: activeFlattenTaskId });
        const response = await fetch(
            `api/files/stop?${query}`,
            { method: "POST" }
        );

        if (!response.ok) {
            throw new Error(await response.text());
        }

        stopFlattenWasRequested = true;
        flattenResult.textContent = "Stop requested …";
    } catch (error) {
        flattenResult.textContent = `Stop request failed: Please check the path and server logs for more details.`;
    } finally {
        if (activeFlattenTaskId) {
            stopFlattenButton.disabled = false;
        }
    }
});
