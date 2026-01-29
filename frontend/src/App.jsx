import React from "react";
import { BrowserRouter, Link, Route, Routes } from "react-router-dom";
import AdminPage from "./pages/AdminPage";
import Home from "./Home";

export default function App() {
  return (
    <BrowserRouter>
      <div
        style={{
          padding: 16,
          borderBottom: "1px solid #eee",
          display: "flex",
          gap: 12,
        }}
      >
        <Link to="/">Home</Link>
        <Link to="/admin">Admin</Link>
      </div>

      <Routes>
        <Route
          path="/"
          element={<Home />}
        />
        <Route
          path="/admin"
          element={<AdminPage />}
        />
      </Routes>
    </BrowserRouter>
  );
}
