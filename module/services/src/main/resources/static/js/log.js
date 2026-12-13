/**
 * Loads the application log and displays its contents.
 */
document.getElementById("showLogButton").addEventListener("click", async () => {
    const logOutput = document.getElementById("logOutput");
    logOutput.textContent = "Loading log...";

    try {
        const response = await fetch("api/files/log");
        if (!response.ok) {
            logOutput.textContent = `Failed to load log (HTTP ${response.status}).`;
            return;
        }
        logOutput.textContent = await response.text();
    } catch (error) {
        logOutput.textContent = error.message;
    }
});


/**
 * Clears the application log after user confirmation.
 */
document.getElementById("clearLogButton").addEventListener("click", async () => {
    if (!confirm("Are you sure you want to clear the log?")) return;

    const logOutput = document.getElementById("logOutput");

    try {
        const response = await fetch("api/files/log/clear", {
            method: "POST"
        });
        if (!response.ok) {
            logOutput.textContent = `Failed to clear log (HTTP ${response.status}).`;
            return;
        }
        logOutput.textContent = "Log cleared.";
    } catch (error) {
        logOutput.textContent = error.message;
    }
});