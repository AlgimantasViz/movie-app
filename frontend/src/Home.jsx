// frontend/src/Home.jsx
import React, { useEffect, useState } from "react";
import { api } from "./api";

export default function Home() {
  const [health, setHealth] = useState(null);
  const [categories, setCategories] = useState([]);
  const [movies, setMovies] = useState([]);

  const [query, setQuery] = useState("");
  const [loading, setLoading] = useState(false);
  const [err, setErr] = useState("");

  // Pirmas užkrovimas: health + categories + visi movies
  async function loadInitial() {
    try {
      setErr("");
      setLoading(true);
      const [h, cats, movs] = await Promise.all([
        api.getHealth(),
        api.getCategories(),
        api.getMovies(),
      ]);
      setHealth(h);
      setCategories(cats);
      setMovies(movs);
    } catch (e) {
      setErr(e.message);
    } finally {
      setLoading(false);
    }
  }

  // Užkrauna tik filmus (visus arba pagal query)
  async function loadMovies(q) {
    try {
      setErr("");
      setLoading(true);
      const movs = await api.getMovies(q);
      setMovies(movs);
    } catch (e) {
      setErr(e.message);
    } finally {
      setLoading(false);
    }
  }

  async function search() {
    const q = query.trim();
    // jei tuščia -> load all (t.y. visi filmai)
    return loadMovies(q === "" ? undefined : q);
  }

  function onKeyDown(e) {
    if (e.key === "Enter") {
      e.preventDefault();
      search();
    }
  }

  useEffect(() => {
    loadInitial();
  }, []);

  return (
    <div style={{ maxWidth: 1100, margin: "0 auto", padding: 24 }}>
      <h1>Movie App</h1>

      {err && (
        <div
          style={{
            background: "#ffe9e9",
            border: "1px solid #ffb3b3",
            padding: 12,
            borderRadius: 8,
            marginBottom: 16,
          }}
        >
          <b>Error:</b> {err}
        </div>
      )}

      <h2>Health</h2>
      <pre
        style={{
          background: "#f6f6f6",
          padding: 12,
          borderRadius: 8,
          overflow: "auto",
        }}
      >
        {health ? JSON.stringify(health, null, 2) : "Loading..."}
      </pre>

      <h2>Categories ({categories.length})</h2>
      <div style={{ display: "flex", gap: 8, flexWrap: "wrap" }}>
        {categories.map((c) => (
          <span
            key={c.id}
            style={{
              border: "1px solid #ddd",
              padding: "6px 10px",
              borderRadius: 999,
              background: "#fff",
            }}
          >
            {c.name} (id: {c.id})
          </span>
        ))}
      </div>

      <h2 style={{ marginTop: 24 }}>Movies ({movies.length})</h2>

      <div style={{ display: "flex", gap: 8, marginBottom: 12 }}>
        <input
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          onKeyDown={onKeyDown}
          placeholder="search..."
          style={{
            flex: 1,
            padding: 8,
            borderRadius: 8,
            border: "1px solid #ddd",
          }}
        />
        <button onClick={search} disabled={loading}>
          Search
        </button>
        <button
          onClick={() => {
            setQuery("");
            loadMovies(); // visi
          }}
          disabled={loading}
        >
          Reload
        </button>
      </div>

      {loading ? <p>Loading...</p> : null}

      <div
        style={{
          display: "grid",
          gridTemplateColumns: "repeat(2, minmax(0, 1fr))",
          gap: 12,
        }}
      >
        {movies.map((m) => (
          <div
            key={m.id}
            style={{
              border: "1px solid #e5e5e5",
              borderRadius: 12,
              padding: 12,
              background: "#fff",
            }}
          >
            <b>{m.title}</b>
            <div style={{ color: "#555", marginTop: 6 }}>{m.description}</div>
            <div style={{ marginTop: 10, fontSize: 14 }}>
              ⭐ {m.imdbRating} · <b>{m.categoryName}</b> (id:{m.categoryId})
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
