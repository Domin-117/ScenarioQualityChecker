(() => {
    const editorSection = document.getElementById("editor");
    if (!editorSection) return;

    const titleInput = document.getElementById("title");
    const actorInput = document.getElementById("actor");
    const addActorBtn = document.getElementById("add-actor");
    const actorsContainer = document.getElementById("actors");
    const systemActorInput = document.getElementById("system-actor");
    const stepsContainer = document.getElementById("steps");
    const addStepBtn = document.getElementById("add-step");
    const clearBtn = document.getElementById("clear");
    const messageBox = document.getElementById("message");

    const state = {
        title: "",
        systemActor: "",
        actors: [],
        steps: [createStep()],
        editingActorIndex: -1
    };

    const stepElements = new Map();
    const subScenarioElements = new Map();

    const titleErrorEl = createErrorEl("title-error");
    const systemActorErrorEl = createErrorEl("system-actor-error");
    const actorErrorEl = createErrorEl("actor-error");
    const validationBox = document.createElement("div");
    validationBox.id = "editor-validation";
    validationBox.setAttribute("role", "alert");
    validationBox.hidden = true;

    if (titleInput) titleInput.insertAdjacentElement("afterend", titleErrorEl);
    if (systemActorInput) systemActorInput.insertAdjacentElement("afterend", systemActorErrorEl);
    const actorRow = actorInput ? actorInput.closest(".row") : null;
    if (actorRow) actorRow.insertAdjacentElement("afterend", actorErrorEl);

    const actionsEnd = editorSection.querySelector(".actions.end");
    if (actionsEnd) {
        editorSection.insertBefore(validationBox, actionsEnd);
    } else {
        editorSection.appendChild(validationBox);
    }

    function createErrorEl(id) {
        const el = document.createElement("span");
        if (id) el.id = id;
        el.className = "field-error";
        el.hidden = true;
        return el;
    }

    function createStep(text = "", subScenarios = []) {
        return { text, subScenarios };
    }

    function createSubScenario(steps = [createStep()], title = "") {
        return { title, steps };
    }

    function setMessage(text, isError = false) {
        if (!messageBox) return;
        messageBox.textContent = text;
        messageBox.className = text ? (isError ? "error" : "success") : "";
    }

    function setFieldError(inputEl, errorEl, text) {
        if (inputEl) {
            inputEl.classList.toggle("is-invalid", Boolean(text));
            if (text) {
                inputEl.setAttribute("aria-invalid", "true");
            } else {
                inputEl.removeAttribute("aria-invalid");
            }
        }
        if (errorEl) {
            errorEl.textContent = text || "";
            errorEl.hidden = !text;
        }
    }

    function clearValidationErrors() {
        setFieldError(titleInput, titleErrorEl, "");
        setFieldError(systemActorInput, systemActorErrorEl, "");

        stepElements.forEach(({ input, errorEl }) => {
            setFieldError(input, errorEl, "");
        });

        subScenarioElements.forEach(({ container, errorEl }) => {
            container.classList.remove("is-invalid");
            errorEl.textContent = "";
            errorEl.hidden = true;
        });

        validationBox.hidden = true;
        validationBox.replaceChildren();
    }

    function hideSummaryIfResolved() {
        if (!editorSection.querySelector(".is-invalid") && state.steps.length > 0) {
            validationBox.hidden = true;
            validationBox.replaceChildren();
        }
    }

    function normalizeSteps(rawSteps) {
        if (!Array.isArray(rawSteps)) return [];

        return rawSteps.map((rawStep) => {
            const text = rawStep && typeof rawStep.text === "string" ? rawStep.text : "";
            const rawSubs = rawStep && Array.isArray(rawStep.subScenarios) ? rawStep.subScenarios : [];
            const subScenarios = rawSubs.map((rawSub) => {
                const subTitle = rawSub && typeof rawSub.title === "string" ? rawSub.title : "";
                return createSubScenario(normalizeSteps(rawSub && rawSub.steps), subTitle);
            });
            return createStep(text, subScenarios);
        });
    }

    function serializeSteps(steps) {
        return steps.map((step) => {
            const serialized = { text: step.text.trim() };
            if (step.subScenarios.length > 0) {
                serialized.subScenarios = step.subScenarios.map((sub) => {
                    const serializedSub = {};
                    if (typeof sub.title === "string" && sub.title.trim()) {
                        serializedSub.title = sub.title.trim();
                    }
                    serializedSub.steps = serializeSteps(sub.steps);
                    return serializedSub;
                });
            }
            return serialized;
        });
    }

    function validateActorName(rawName, ignoreIndex = -1) {
        const name = rawName.trim();
        if (!name) return { ok: false, error: "Wpisz nazwę aktora." };

        const lower = name.toLowerCase();
        if (state.actors.some((actor, idx) => idx !== ignoreIndex && actor.toLowerCase() === lower)) {
            return { ok: false, error: "Taki aktor już istnieje na liście." };
        }
        if (state.systemActor.trim() && state.systemActor.trim().toLowerCase() === lower) {
            return { ok: false, error: "Ten aktor jest już wpisany jako aktor systemowy." };
        }
        return { ok: true, value: name };
    }

    function handleAddActor() {
        if (!actorInput) return;
        const result = validateActorName(actorInput.value);
        if (!result.ok) {
            setFieldError(actorInput, actorErrorEl, result.error);
            actorInput.focus();
            return;
        }
        state.actors.push(result.value);
        state.editingActorIndex = -1;
        actorInput.value = "";
        setFieldError(actorInput, actorErrorEl, "");
        renderActors();
        actorInput.focus();
    }

    function renderActors() {
        if (!actorsContainer) return;
        actorsContainer.replaceChildren();

        if (state.actors.length === 0) {
            const empty = document.createElement("p");
            empty.className = "empty-note";
            empty.textContent = "Brak dodanych aktorów zewnętrznych.";
            actorsContainer.appendChild(empty);
            return;
        }

        state.actors.forEach((actorName, index) => {
            const item = document.createElement("div");
            item.className = "actor-item";

            if (state.editingActorIndex === index) {
                item.classList.add("is-editing");
                const editRow = document.createElement("div");
                editRow.className = "actor-edit-row";

                const editInput = document.createElement("input");
                editInput.type = "text";
                editInput.value = actorName;
                editInput.setAttribute("aria-label", `Edytuj nazwę aktora ${actorName}`);

                const editError = createErrorEl(`actor-edit-error-${index}`);

                const saveBtn = document.createElement("button");
                saveBtn.type = "button";
                saveBtn.className = "btn-small btn-soft";
                saveBtn.textContent = "Zapisz";

                const cancelBtn = document.createElement("button");
                cancelBtn.type = "button";
                cancelBtn.className = "btn-small";
                cancelBtn.textContent = "Anuluj";

                const commitEdit = () => {
                    const result = validateActorName(editInput.value, index);
                    if (!result.ok) {
                        setFieldError(editInput, editError, result.error);
                        editInput.focus();
                        return;
                    }
                    state.actors[index] = result.value;
                    state.editingActorIndex = -1;
                    renderActors();
                };

                const cancelEdit = () => {
                    state.editingActorIndex = -1;
                    renderActors();
                };

                editInput.addEventListener("input", () => setFieldError(editInput, editError, ""));
                editInput.addEventListener("keydown", (event) => {
                    if (event.key === "Enter") {
                        event.preventDefault();
                        commitEdit();
                    } else if (event.key === "Escape") {
                        event.preventDefault();
                        cancelEdit();
                    }
                });

                saveBtn.addEventListener("click", commitEdit);
                cancelBtn.addEventListener("click", cancelEdit);

                const btnGroup = document.createElement("div");
                btnGroup.className = "actor-actions";
                btnGroup.append(saveBtn, cancelBtn);

                editRow.append(editInput, btnGroup);
                item.append(editRow, editError);
                actorsContainer.appendChild(item);

                requestAnimationFrame(() => {
                    editInput.focus();
                    editInput.select();
                });
                return;
            }

            const nameSpan = document.createElement("span");
            nameSpan.className = "actor-name";
            nameSpan.textContent = actorName;

            const actions = document.createElement("div");
            actions.className = "actor-actions";

            const editBtn = document.createElement("button");
            editBtn.type = "button";
            editBtn.className = "btn-small";
            editBtn.textContent = "Edytuj";
            editBtn.setAttribute("aria-label", `Edytuj aktora ${actorName}`);
            editBtn.addEventListener("click", () => {
                state.editingActorIndex = index;
                renderActors();
            });

            const removeBtn = document.createElement("button");
            removeBtn.type = "button";
            removeBtn.className = "btn-small btn-danger-ghost";
            removeBtn.textContent = "Usuń";
            removeBtn.setAttribute("aria-label", `Usuń aktora ${actorName}`);
            removeBtn.addEventListener("click", () => {
                state.actors.splice(index, 1);
                if (state.editingActorIndex === index) {
                    state.editingActorIndex = -1;
                } else if (state.editingActorIndex > index) {
                    state.editingActorIndex -= 1;
                }
                renderActors();
            });

            actions.append(editBtn, removeBtn);
            item.append(nameSpan, actions);
            actorsContainer.appendChild(item);
        });
    }

    function renderStepList(steps, container, prefix, depth, focusTarget = null) {
        if (steps.length === 0) {
            const empty = document.createElement("p");
            empty.className = "empty-note";
            empty.textContent = depth === 0
                ? "Brak kroków scenariusza. Kliknij „+ Dodaj krok”."
                : "Brak kroków w tym podscenariuszu.";
            container.appendChild(empty);
            return;
        }

        steps.forEach((step, index) => {
            const stepNumber = prefix ? `${prefix}.${index + 1}` : `${index + 1}`;
            const card = document.createElement("div");
            card.className = "step-card";

            const mainRow = document.createElement("div");
            mainRow.className = "step-main";

            const badge = document.createElement("span");
            badge.className = "number";
            badge.textContent = stepNumber;

            const input = document.createElement("input");
            input.type = "text";
            input.value = step.text;
            input.placeholder = depth === 0
                ? "Wpisz treść kroku (np. Bibliotekarz wybiera opcję...)"
                : "Wpisz treść kroku podscenariusza";
            input.setAttribute("aria-label", `Treść kroku ${stepNumber}`);

            const errorEl = createErrorEl("");
            stepElements.set(step, { input, errorEl });

            input.addEventListener("input", () => {
                step.text = input.value;
                setFieldError(input, errorEl, "");
                hideSummaryIfResolved();
            });

            mainRow.append(badge, input);

            const actions = document.createElement("div");
            actions.className = "step-actions";

            const addSubBtn = document.createElement("button");
            addSubBtn.type = "button";
            addSubBtn.className = "btn-small btn-soft";
            addSubBtn.textContent = "+ Podscenariusz";
            addSubBtn.setAttribute("aria-label", `Dodaj podscenariusz do kroku ${stepNumber}`);
            addSubBtn.addEventListener("click", () => {
                const newStep = createStep();
                step.subScenarios.push(createSubScenario([newStep]));
                renderSteps(newStep);
                hideSummaryIfResolved();
            });

            const removeStepBtn = document.createElement("button");
            removeStepBtn.type = "button";
            removeStepBtn.className = "btn-small btn-danger-ghost";
            removeStepBtn.textContent = "Usuń krok";
            removeStepBtn.setAttribute("aria-label", `Usuń krok ${stepNumber}`);
            removeStepBtn.addEventListener("click", () => {
                steps.splice(index, 1);
                renderSteps();
                hideSummaryIfResolved();
            });

            actions.append(addSubBtn, removeStepBtn);
            card.append(mainRow, errorEl, actions);

            if (step.subScenarios.length > 0) {
                const subsWrapper = document.createElement("div");
                subsWrapper.className = "sub-scenarios";

                step.subScenarios.forEach((sub, subIdx) => {
                    const subBox = document.createElement("div");
                    subBox.className = "sub-scenario";
                    subBox.dataset.parity = (depth + 1) % 2 === 1 ? "odd" : "even";

                    const subHeader = document.createElement("div");
                    subHeader.className = "sub-scenario-header";

                    const labelWrap = document.createElement("div");
                    labelWrap.className = "sub-scenario-label";

                    const labelTitle = document.createElement("span");
                    labelTitle.textContent = step.subScenarios.length > 1
                        ? `Podscenariusz ${subIdx + 1} (krok ${stepNumber})`
                        : `Podscenariusz kroku ${stepNumber}`;

                    const levelBadge = document.createElement("span");
                    levelBadge.className = "depth-badge";
                    levelBadge.textContent = `Poziom ${depth + 2}`;

                    labelWrap.append(labelTitle, levelBadge);

                    if (sub.title && sub.title.trim()) {
                        const subTitleTag = document.createElement("span");
                        subTitleTag.className = "sub-title";
                        subTitleTag.textContent = `— ${sub.title.trim()}`;
                        labelWrap.appendChild(subTitleTag);
                    }

                    const removeSubBtn = document.createElement("button");
                    removeSubBtn.type = "button";
                    removeSubBtn.className = "btn-small btn-danger-ghost";
                    removeSubBtn.textContent = "Usuń podscenariusz";
                    removeSubBtn.setAttribute(
                        "aria-label",
                        `Usuń podscenariusz ${subIdx + 1} kroku ${stepNumber}`
                    );
                    removeSubBtn.addEventListener("click", () => {
                        step.subScenarios.splice(subIdx, 1);
                        renderSteps();
                        hideSummaryIfResolved();
                    });

                    subHeader.append(labelWrap, removeSubBtn);

                    const subStepsContainer = document.createElement("div");
                    subStepsContainer.className = "sub-steps";

                    const subErrorEl = createErrorEl("");
                    subScenarioElements.set(sub, { container: subBox, errorEl: subErrorEl });

                    renderStepList(sub.steps, subStepsContainer, stepNumber, depth + 1, focusTarget);

                    const addSubStepBtn = document.createElement("button");
                    addSubStepBtn.type = "button";
                    addSubStepBtn.className = "add add-sub-step";
                    addSubStepBtn.textContent = "+ Dodaj krok w podscenariuszu";
                    addSubStepBtn.addEventListener("click", () => {
                        const newStep = createStep();
                        sub.steps.push(newStep);
                        renderSteps(newStep);
                        hideSummaryIfResolved();
                    });

                    subBox.append(subHeader, subStepsContainer, subErrorEl, addSubStepBtn);
                    subsWrapper.appendChild(subBox);
                });

                card.appendChild(subsWrapper);
            }

            container.appendChild(card);

            if (focusTarget === step) {
                requestAnimationFrame(() => {
                    input.focus();
                    input.scrollIntoView({ block: "nearest" });
                });
            }
        });
    }

    function renderSteps(focusTarget = null) {
        if (!stepsContainer) return;
        stepElements.clear();
        subScenarioElements.clear();
        stepsContainer.replaceChildren();
        renderStepList(state.steps, stepsContainer, "", 0, focusTarget);
    }

    function validateScenarioState() {
        clearValidationErrors();
        const errors = [];
        let firstInvalidEl = null;

        const recordInvalid = (el) => {
            if (!firstInvalidEl && el) firstInvalidEl = el;
        };

        if (!state.title.trim()) {
            const msg = "Podaj tytuł scenariusza.";
            setFieldError(titleInput, titleErrorEl, msg);
            errors.push(msg);
            recordInvalid(titleInput);
        }

        if (!state.systemActor.trim()) {
            const msg = "Podaj aktora systemowego.";
            setFieldError(systemActorInput, systemActorErrorEl, msg);
            errors.push(msg);
            recordInvalid(systemActorInput);
        }

        if (state.steps.length === 0) {
            errors.push("Dodaj co najmniej jeden krok scenariusza.");
            recordInvalid(addStepBtn);
        } else {
            const checkSteps = (steps, prefix) => {
                steps.forEach((step, index) => {
                    const num = prefix ? `${prefix}.${index + 1}` : `${index + 1}`;
                    if (!step.text.trim()) {
                        const refs = stepElements.get(step);
                        setFieldError(refs ? refs.input : null, refs ? refs.errorEl : null, "Wpisz treść kroku.");
                        errors.push(`Krok ${num}: wpisz treść kroku.`);
                        recordInvalid(refs ? refs.input : null);
                    }
                    step.subScenarios.forEach((sub, subIdx) => {
                        if (sub.steps.length === 0) {
                            const subRefs = subScenarioElements.get(sub);
                            if (subRefs) {
                                subRefs.container.classList.add("is-invalid");
                                subRefs.errorEl.textContent = "Podscenariusz musi zawierać co najmniej jeden krok.";
                                subRefs.errorEl.hidden = false;
                                recordInvalid(subRefs.container);
                            }
                            const subLabel = step.subScenarios.length > 1
                                ? `Podscenariusz ${subIdx + 1} kroku ${num}`
                                : `Podscenariusz kroku ${num}`;
                            errors.push(`${subLabel}: dodaj co najmniej jeden krok lub usuń pusty podscenariusz.`);
                        } else {
                            checkSteps(sub.steps, num);
                        }
                    });
                });
            };

            checkSteps(state.steps, "");
        }

        if (errors.length > 0) {
            const heading = document.createElement("strong");
            heading.textContent = "Popraw nieprawidłowo uzupełnione pola:";

            const list = document.createElement("ul");
            errors.forEach((errText) => {
                const li = document.createElement("li");
                li.textContent = errText;
                list.appendChild(li);
            });

            validationBox.replaceChildren(heading, list);
            validationBox.hidden = false;

            const activeTag = document.activeElement ? document.activeElement.tagName : "";
            if (firstInvalidEl && activeTag !== "INPUT" && activeTag !== "TEXTAREA") {
                firstInvalidEl.scrollIntoView({ block: "nearest" });
                if (typeof firstInvalidEl.focus === "function") {
                    firstInvalidEl.focus();
                }
            }

            return false;
        }

        return true;
    }

    function getScenario() {
        if (titleInput) state.title = titleInput.value;
        if (systemActorInput) state.systemActor = systemActorInput.value;

        if (!validateScenarioState()) return null;

        return {
            title: state.title.trim(),
            actors: [...state.actors],
            systemActor: state.systemActor.trim(),
            steps: serializeSteps(state.steps)
        };
    }

    function setScenario(data) {
        if (!data || typeof data !== "object" || Array.isArray(data)) {
            setMessage("Niepoprawny format danych scenariusza.", true);
            return;
        }

        state.title = typeof data.title === "string" ? data.title : "";
        state.systemActor = typeof data.systemActor === "string" ? data.systemActor : "";
        state.actors = Array.isArray(data.actors)
            ? data.actors.filter((a) => typeof a === "string").map((a) => a.trim()).filter(Boolean)
            : [];
        state.steps = normalizeSteps(data.steps);
        state.editingActorIndex = -1;

        if (titleInput) titleInput.value = state.title;
        if (systemActorInput) systemActorInput.value = state.systemActor;
        if (actorInput) {
            actorInput.value = "";
            setFieldError(actorInput, actorErrorEl, "");
        }

        renderActors();
        renderSteps();
        clearValidationErrors();
    }

    function clearScenario() {
        state.title = "";
        state.systemActor = "";
        state.actors = [];
        state.steps = [createStep()];
        state.editingActorIndex = -1;

        if (titleInput) titleInput.value = "";
        if (systemActorInput) systemActorInput.value = "";
        if (actorInput) {
            actorInput.value = "";
            setFieldError(actorInput, actorErrorEl, "");
        }

        renderActors();
        renderSteps();
        clearValidationErrors();
        document.dispatchEvent(new Event("scenario-cleared"));
    }

    if (titleInput) {
        titleInput.addEventListener("input", () => {
            state.title = titleInput.value;
            setFieldError(titleInput, titleErrorEl, "");
            hideSummaryIfResolved();
        });
    }

    if (systemActorInput) {
        systemActorInput.addEventListener("input", () => {
            state.systemActor = systemActorInput.value;
            setFieldError(systemActorInput, systemActorErrorEl, "");
            hideSummaryIfResolved();
        });
    }

    if (actorInput) {
        actorInput.addEventListener("input", () => setFieldError(actorInput, actorErrorEl, ""));
        actorInput.addEventListener("keydown", (event) => {
            if (event.key === "Enter") {
                event.preventDefault();
                handleAddActor();
            }
        });
    }

    if (addActorBtn) {
        addActorBtn.addEventListener("click", handleAddActor);
        addActorBtn.disabled = false;
    }

    if (addStepBtn) {
        addStepBtn.addEventListener("click", () => {
            const newStep = createStep();
            state.steps.push(newStep);
            renderSteps(newStep);
            hideSummaryIfResolved();
        });
        addStepBtn.disabled = false;
    }

    if (clearBtn) {
        clearBtn.addEventListener("click", () => {
            clearScenario();
            setMessage("Wyczyszczono formularz scenariusza.");
        });
        clearBtn.disabled = false;
    }

    window.getScenario = getScenario;
    window.setScenario = setScenario;
    window.clearScenario = clearScenario;

    renderActors();
    renderSteps();
})();