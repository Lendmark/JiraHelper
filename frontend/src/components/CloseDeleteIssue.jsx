import {useState} from "react";
import axios from "axios";
import {deleteIssues} from "../api/JiraApi.js";
import {closeIssues} from "../api/JiraApi.js";
import "../css/CloseDeleteIssue.css";

export default function CloseDelete() {
    const [input, setInput] = useState("");
    const [message, setMessage] = useState("");

    const parseInput = () => {
        const parts = input.split(",").map(p => p.trim());
        let result = [];

        parts.forEach(part => {
            if (part.includes("->")) {
                const [start, end] = part.split("->");
                const prefix = start.split("-")[0];
                const startNum = parseInt(start.split("-")[1]);
                const endNum = parseInt(end);

                for (let i = startNum; i <= endNum; i++) {
                    result.push(`${prefix}-${i}`);
                }
            } else {
                result.push(part);
            }
        });

        return result;
    };

    const deleteIssues = async () => {
        const issues = parseInput();

        if (!window.confirm(`Are you sure you want to DELETE issues?`)) {
            return;
        }

        try {
            await axios.post("http://localhost:8080/api/issues/delete", {
                issues: issues
            });
            setMessage(`Delete issues: ${issues.join(", ")}`);
            alert("Issues deleted!");
        } catch (err) {
            alert("Error deleting issues");
        }
    };

    const closeIssues = async () => {
        const issues = parseInput();

        try {
            await axios.post("http://localhost:8080/api/issues/close", {
                issues: issues
            });
            setMessage(`Close issues: ${issues.join(", ")}`);
            alert("Issues closed!");
        } catch (err) {
            alert("Error closing issues");
        }
    };

    return (
        <div className="close-card">
            <h2>Close/Delete issues</h2>

            <textarea
                placeholder="Example: SCRUM-1, SCRUM-2, SCRUM-5->10"
                value={input}
                onChange={(e) => setInput(e.target.value)}
            />

            <button className="close-btn" onClick={closeIssues}>
                Close
            </button>

            <button className="delete-btn" onClick={deleteIssues}>
                Delete
            </button>

            {message && <div className="action-message">{message}</div>}
        </div>
    );
}