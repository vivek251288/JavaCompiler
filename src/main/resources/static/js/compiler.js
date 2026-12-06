
const languageSelect = document.getElementById("language");
const codeEditor = document.getElementById("codeEditor");
const customInput = document.getElementById("customInput");

const output = document.getElementById("output");
const status = document.getElementById("status");
const executionTime = document.getElementById("executionTime");

const runBtn = document.getElementById("runBtn");

// Sample code for each language

const sampleCodes = {

    java: `public class Main {
    public static void main(String[] args) {
        System.out.println("Hello Java!");
    }
}`,

    python: `name = input()
print("Hello", name)`,

    cpp: `#include <iostream>
using namespace std;

int main() {
    cout << "Hello C++!" << endl;
    return 0;
}`,

    javascript: `console.log("Hello JavaScript!");`

};

// Load default Java code
codeEditor.value = sampleCodes.java;

// Language dropdown
languageSelect.addEventListener("change", function () {

    const selectedLanguage = this.value;

    codeEditor.value = sampleCodes[selectedLanguage];

    output.textContent = "Output will appear here...";
    status.textContent = "Ready";
    executionTime.textContent = "";

});

// Run code using REST API
async function runCode() {

    const language = languageSelect.value;
    const code = codeEditor.value;
    const input = customInput.value;

    if (!code.trim()) {
        alert("Please enter your code!");
        return;
    }

    runBtn.disabled = true;
    runBtn.textContent = "Running...";

    status.textContent = "Executing...";
    output.textContent = "Please wait...";
    executionTime.textContent = "";

    try {

        const response = await fetch("/api/compiler/run", {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify({
                language: language,
                code: code,
                input: input
            })

        });

        if (!response.ok) {
            throw new Error("Server error: " + response.status);
        }

        const result = await response.json();

        output.textContent = result.output ||
            (result.success
                ? "Program executed successfully. No output."
                : "Execution failed.");

        status.textContent = result.success
            ? "Success"
            : "Failed";

        executionTime.textContent =
            "Execution Time: " + result.executionTimeMs + " ms";

    } catch (error) {

        output.textContent = error.message;
        status.textContent = "Error";

    } finally {

        runBtn.disabled = false;
        runBtn.textContent = "▶ Run Code";

    }
}

// Clear button
function clearCode() {

    codeEditor.value = "";
    customInput.value = "";

    output.textContent = "Output will appear here...";
    status.textContent = "Ready";
    executionTime.textContent = "";

}
