(() => {
    const loadExampleBtn = document.getElementById("load-example");
    const importJsonBtn = document.getElementById("import-json");
    const jsonFileInput = document.getElementById("json-file");
    const exportJsonBtn = document.getElementById("export-json");
    const copyBtn = document.getElementById("copy");
    const exportTxtBtn = document.getElementById("export-txt");
    const previewText = document.getElementById("preview-text");
    const messageBox = document.getElementById("message");

    function setMessage(text, isError = false) {
        if (!messageBox) return;
        messageBox.textContent = text;
        messageBox.className = text ? (isError ? "error" : "success") : "";
    }

    function applyLoadedScenario(data, sourceName) {
        if (typeof setScenario !== "function") {
            setMessage("Brak funkcji setScenario(data) z editor.js.", true);
            return;
        }
        if (!data || typeof data !== "object" || Array.isArray(data)) {
            setMessage("Niepoprawny plik JSON: oczekiwano obiektu scenariusza.", true);
            return;
        }
        setScenario(data);
        setMessage(`Wczytano scenariusz (${sourceName}).`);
    }

    async function handleLoadExample() {
        try {
            const response = await fetch("scenario.json");
            if (!response.ok) {
                throw new Error(`HTTP ${response.status}`);
            }
            const data = await response.json();
            applyLoadedScenario(data, "scenario.json");
        } catch (err) {
            setMessage(`Nie udało się wczytać przykładu: ${err.message}`, true);
        }
    }

    function handleImportClick() {
        if (jsonFileInput) jsonFileInput.click();
    }

    function handleFileSelected(event) {
        const file = event.target.files && event.target.files[0];
        if (!file) return;

        const reader = new FileReader();
        reader.onload = () => {
            try {
                const data = JSON.parse(String(reader.result));
                applyLoadedScenario(data, file.name);
            } catch (err) {
                setMessage(`Błąd odczytu JSON (${file.name}): ${err.message}`, true);
            } finally {
                event.target.value = "";
            }
        };
        reader.onerror = () => {
            setMessage(`Nie udało się odczytać pliku ${file.name}.`, true);
            event.target.value = "";
        };
        reader.readAsText(file, "UTF-8");
    }

    function downloadFile(content, filename, mimeType) {
        const blob = new Blob([content], { type: mimeType });
        const url = URL.createObjectURL(blob);
        const link = document.createElement("a");
        link.href = url;
        link.download = filename;
        document.body.appendChild(link);
        link.click();
        link.remove();
        URL.revokeObjectURL(url);
    }

    function handleExportJson() {
        if (typeof getScenario !== "function") {
            setMessage("Brak funkcji getScenario() z editor.js.", true);
            return;
        }
        const scenario = getScenario();
        if (!scenario) {
            setMessage("Brak danych scenariusza do zapisania.", true);
            return;
        }
        const json = JSON.stringify(scenario, null, 2);
        downloadFile(json, "scenariusz.json", "application/json;charset=utf-8");
        setMessage("Zapisano scenariusz do pliku scenariusz.json.");
    }

    function getPreviewContentOrWarn() {
        if (!previewText || previewText.dataset.hasResult !== "true" || !previewText.textContent.trim()) {
            setMessage("Najpierw wygeneruj podgląd scenariusza przyciskiem „Pokaż”.", true);
            return null;
        }
        return previewText.textContent;
    }

    async function handleCopy() {
        const content = getPreviewContentOrWarn();
        if (!content) return;

        try {
            await navigator.clipboard.writeText(content);
            setMessage("Skopiowano wynik do schowka.");
        } catch (err) {
            setMessage(`Nie udało się skopiować do schowka: ${err.message}`, true);
        }
    }

    function handleExportTxt() {
        const content = getPreviewContentOrWarn();
        if (!content) return;

        const mode = previewText.dataset.mode === "simplified" ? "uproszczony" : "ponumerowany";
        const filename = `scenariusz-${mode}.txt`;
        downloadFile(content, filename, "text/plain;charset=utf-8");
        setMessage(`Pobrano plik ${filename}.`);
    }

    if (loadExampleBtn) {
        loadExampleBtn.addEventListener("click", handleLoadExample);
        loadExampleBtn.disabled = false;
    }

    if (importJsonBtn && jsonFileInput) {
        importJsonBtn.addEventListener("click", handleImportClick);
        jsonFileInput.addEventListener("change", handleFileSelected);
        importJsonBtn.disabled = false;
    }

    if (exportJsonBtn) {
        exportJsonBtn.addEventListener("click", handleExportJson);
        exportJsonBtn.disabled = false;
    }

    if (copyBtn) {
        copyBtn.addEventListener("click", handleCopy);
        copyBtn.disabled = false;
    }

    if (exportTxtBtn) {
        exportTxtBtn.addEventListener("click", handleExportTxt);
        exportTxtBtn.disabled = false;
    }
})();