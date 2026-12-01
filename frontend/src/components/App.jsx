import {useState} from "react";
import SearchIssues from "./SearchIssues.jsx";
import CreateIssue from "./CreateIssue.jsx";
import CloseDeleteIssue from "./CloseDeleteIssue.jsx";
import "../css/menuSwitch.css";

export default function App() {
    const [activeTab, setActiveTab] = useState("create");

    return (
        <div>
            <div className="menu">
                <button
                    className={activeTab === "create" ? "menu-btn active" : "menu-btn"}
                    onClick={() => setActiveTab("create")}
                >
                    Create
                </button>

                <button
                    className={activeTab === "search" ? "menu-btn active" : "menu-btn"}
                    onClick={() => setActiveTab("search")}
                >
                    Search
                </button>

                <button
                    className={activeTab === "closeDelete" ? "menu-btn active" : "menu-btn"}
                    onClick={() => setActiveTab("closeDelete")}
                >
                    Close/Delete
                </button>
            </div>

            {activeTab === "create" && <CreateIssue/>}
            {activeTab === "search" && <SearchIssues/>}
            {activeTab === "closeDelete" && <CloseDeleteIssue/>}

        </div>
    );
}