import axios from "axios";

const API = axios.create({
    baseURL: "http://localhost:8080/api/issues"
});

export const searchIssues = (query) =>
    API.post("/search", query);

export const createIssue = (data) =>
    API.post("", data);

export const deleteIssues = (data) =>
    API.post("/delete", data);

export const closeIssues = (data) =>
    API.post("/close", data);
