
/**
 * Clears the sorting results, duration, and file list.
 */
    document.getElementById("clearsorterfolder").addEventListener("click", () => {
    document.getElementById("sorterResult").textContent = "";
    document.getElementById("sorterTimer").textContent = "";
    document.getElementById("sorterFiles").replaceChildren();
    document.getElementById("clearsorterfolder").hidden = false;
});



/**
 * Clears the flattening results, duration, and file list.
 */
    document.getElementById("clearflattenfolder").addEventListener("click", () => {
    document.getElementById("flattenResult").textContent = "";
    document.getElementById("flattenTimer").textContent = "";
    document.getElementById("flattenFiles").replaceChildren();
    document.getElementById("clearflattenfolder").hidden = false;
});



/**
 * Clears the duplicate search results, duration, and file list.
 */
    document.getElementById("clearDuplicatesButton").addEventListener("click", () => {
    document.getElementById("findDuplicatesResult").textContent = "";
    document.getElementById("findDuplicatesTimer").textContent = "";
    document.getElementById("findDuplicatesFiles").replaceChildren();
    document.getElementById("clearDuplicatesButton").hidden = false;
});
