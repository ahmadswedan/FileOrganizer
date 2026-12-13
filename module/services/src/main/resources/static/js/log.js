document.getElementById("showLogButton").addEventListener("click", async () => {
    const logOutput = document.getElementById("logOutput");
    logOutput.textContent = "Loading log...";

    try {
        const response = await fetch("api/files/log");
        if (!response.ok) {
            throw new Error(`Failed to load log (HTTP ${response.status}).`);
        }
        logOutput.textContent = await response.text();
    } catch (error) {
        logOutput.textContent = error.message;
    }
});


document.getElementById("clearLogButton").addEventListener("click", async () => {
    if (!confirm("Are you sure you want to clear the log?")) return;

    const logOutput = document.getElementById("logOutput");

    try {
        const response = await fetch("api/files/log/clear", {
            method: "POST"
        });
        if (!response.ok) {
            throw new Error(`Failed to clear log (HTTP ${response.status}).`);
        }
        logOutput.textContent = "Log cleared.";
    } catch (error) {
        logOutput.textContent = error.message;
    }
});