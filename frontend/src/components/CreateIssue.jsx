import {useState} from "react";
import {createIssue} from "../api/JiraApi";
import "../css/CreateIssue.css";

export default function CreateIssue() {
    const [form, setForm] = useState({
        summary: "",
        description: "",
        priority: "Medium",
        assignee: "",
        labels: [],
        issuetype: "Task",
        parentKey: "",
        storyPoint: ""
    });

    const handleChange = (e) => {
        if (e.target.name === "labels") return;
        setForm({...form, [e.target.name]: e.target.value});
    };

    const handleCreate = async () => {
        try {
            const payload = {
                summary: form.summary,
                description: form.description,
                priority: form.priority,
                assignee: form.assignee,
                labels: form.labels,
                issuetype: form.issuetype,
                parentKey: form.parentKey || null,
                storyPoint: form.storyPoint || null
            };

            await createIssue(payload);
            alert("Task utworzony!");
        } catch (err) {
            alert("Błąd podczas tworzenia taska");
        }
    };

    return (
        <div className="create-card">
            <h2>Create new issue</h2>

            <label>Title</label>
            <input name="summary" placeholder="Issue title" onChange={handleChange}/>

            <label>Issue type</label>
            <select name="issuetype" onChange={handleChange}>
                <option value="Task">Task</option>
                <option value="Subtask">Subtask</option>
                <option value="Bug">Bug</option>
                <option value="Story">Story</option>
                <option value="Epic">Epic</option>
            </select>

            <label>Parent issue</label>
            <input
                className="create-input"
                value={form.parentKey}
                onChange={(e) => setForm({...form, parentKey: e.target.value})}
                placeholder="Example: SCRUM-123"
            />

            <label>Assignee</label>
            <input
                name="assignee"
                placeholder="email or accountID"
                onChange={handleChange}
            />

            <label>Description</label>
            <textarea name="description" placeholder="Describe the issue" onChange={handleChange}/>

            <label>Priority</label>
            <select name="priority" value={form.priority} onChange={handleChange}>
                <option value="High">High</option>
                <option value="Medium">Medium</option>
                <option value="Low">Low</option>
            </select>

            <label>Story Points</label>
            <select
                name="storyPoint"
                value={form.storyPoint}
                onChange={handleChange}
            >
                <option value="1">1</option>
                <option value="2">2</option>
                <option value="3">3</option>
                <option value="5">5</option>
                <option value="8">8</option>
                <option value="13">13</option>
                <option value="21">21</option>
            </select>

            <label>Labels</label>
            <select
                name="labels"
                multiple
                size={5}
                value={form.labels}
                onChange={(e) => {
                    const selected = Array.from(e.target.selectedOptions).map(o => o.value);
                    setForm({...form, labels: selected});
                }}
            >
                <option value="Project_X">Project_X</option>
                <option value="Project_Y">Project_Y</option>
                <option value="Project_Z">Project_Z</option>
                <option value="Project_Q">Project_Q</option>
                <option value="Project_W">Project_W</option>
            </select>

            <button className="create-btn" onClick={handleCreate}>Create</button>
        </div>
    );
}
