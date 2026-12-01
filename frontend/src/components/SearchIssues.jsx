import { useState } from "react";
import { searchIssues } from "../api/jiraApi";
import "../css/SearchIssue.css";

export default function SearchIssues() {
    const [searchType, setSearchType] = useState("summary");
    const [query, setQuery] = useState("");
    const [result, setResult] = useState(null);
    const placeholders = {
        summary: "Enter title…",
        label: "Enter label…",
        assignee: "Enter assignee email…",
        sprint: "Enter sprint name or number…"
    };

    const handleSearch = async () => {
        try {
            const res = await searchIssues({
                type: searchType,
                value: query
            });
            setResult(res.data);
        } catch (e) {
            alert("Error while searching");
        }
    };

    return (
        <div className="search-card">
            <h2>Search issues</h2>

            <label>Search by</label>
            <select
                className="search-input"
                value={searchType}
                onChange={(e) => setSearchType(e.target.value)}
            >
                <option value="summary">Title</option>
                <option value="label">Label</option>
                <option value="assignee">Assignee</option>
                <option value="sprint">Sprint</option>
            </select>

            <input
                className="search-input"
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                placeholder={placeholders[searchType]}
            />

            <button className="search-btn" onClick={handleSearch}>
                Search
            </button>

            {result && (
                <div className="search-results">
                    <pre>{JSON.stringify(result, null, 2)}</pre>
                </div>
            )}
        </div>
    );
}
