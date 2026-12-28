(() => {
    const modeSelect = document.getElementById("mode");
    const levelInput = document.getElementById("level");
    const showPreviewBtn = document.getElementById("show-preview");
    const previewText = document.getElementById("preview-text");
    const messageBox = document.getElementById("message");

    const defaultPreviewText = previewText ? previewText.textContent : "";

    function setMessage(text, isError = false) {
        if (!messageBox) return;
        messageBox.textContent = text;
        messageBox.className = text ? (isError ? "error" : "success") : "";
    }

    function updateLevelState() {
        if (!modeSelect || !levelInput) return;
        const isSimplified = modeSelect.value === "simplified";
        levelInput.disabled = !isSimplified;
    }

    function formatScenarioAsText(scenario, depth = 0, prefix = "") {
        if (!scenario) return "";
        const lines = [];

        if (depth === 0) {
            if (scenario.title) lines.push(`Tytuł: ${scenario.title}`);
            if (Array.isArray(scenario.actors) && scenario.actors.length > 0) {
                lines.push(`Aktorzy: ${scenario.actors.join(", ")}`);
            }
            if (scenario.systemActor) {
                lines.push(`Aktor systemowy: ${scenario.systemActor}`);
            }
            if (lines.length > 0) lines.push("");
        }

        const steps = Array.isArray(scenario.steps) ? scenario.steps : [];
        const indent = "    ".repeat(depth);

        steps.forEach((step, index) => {
            const stepNumber = prefix ? `${prefix}${index + 1}.` : `${index + 1}.`;
            lines.push(`${indent}${stepNumber} ${step && step.text ? step.text : ""}`);

            if (step && Array.isArray(step.subScenarios)) {
                step.subScenarios.forEach((sub) => {
                    const subText = formatScenarioAsText(sub, depth + 1, stepNumber);
                    if (subText) lines.push(subText);
                });
            }
        });

        return lines.join("\n");
    }

    async function callPostScenario(url, scenario) {
        if (typeof postScenario === "function") {
            return await postScenario(url, scenario);
        }
        const response = await fetch(url, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(scenario)
        });
        const data = await response.json().catch(() => ({}));
        if (!response.ok) {
            throw new Error(data.error || `Błąd serwera (${response.status})`);
        }
        return data;
    }

    async function handleShowPreview() {
        if (!previewText) return;

        if (typeof getScenario !== "function") {
            setMessage("Brak funkcji getScenario() z editor.js.", true);
            return;
        }

        const scenario = getScenario();
        if (!scenario) {
            setMessage("Uzupełnij lub wczytaj scenariusz przed wygenerowaniem podglądu.", true);
            return;
        }

        const mode = modeSelect ? modeSelect.value : "numbered";

        try {
            if (mode === "numbered") {
                const result = await callPostScenario("/api/scenarios/numbered", scenario);
                previewText.textContent = result && typeof result.numberedScenario === "string"
                    ? result.numberedScenario
                    : "";
                previewText.dataset.mode = "numbered";
                previewText.dataset.hasResult = "true";
                setMessage("Wygenerowano ponumerowany scenariusz.");
            } else {
                const level = levelInput ? parseInt(levelInput.value, 10) : 1;
                if (Number.isNaN(level) || level < 1) {
                    setMessage("Poziom uproszczenia musi być liczbą całkowitą >= 1.", true);
                    return;
                }
                const simplified = await callPostScenario(`/api/scenarios/simplify?level=${level}`, scenario);
                previewText.textContent = formatScenarioAsText(simplified);
                previewText.dataset.mode = "simplified";
                previewText.dataset.hasResult = "true";
                setMessage(`Uproszczono scenariusz do poziomu ${level}.`);
            }
        } catch (err) {
            setMessage(err.message || "Błąd podczas pobierania podglądu scenariusza.", true);
        }
    }

    function handleScenarioCleared() {
        if (previewText) {
            previewText.textContent = defaultPreviewText;
            delete previewText.dataset.mode;
            delete previewText.dataset.hasResult;
        }
        if (modeSelect) modeSelect.value = "numbered";
        if (levelInput) levelInput.value = "1";
        updateLevelState();
    }

    if (modeSelect) {
        modeSelect.addEventListener("change", updateLevelState);
        updateLevelState();
    }

    if (showPreviewBtn) {
        showPreviewBtn.addEventListener("click", handleShowPreview);
        showPreviewBtn.disabled = false;
    }

    document.addEventListener("scenario-cleared", handleScenarioCleared);
})();