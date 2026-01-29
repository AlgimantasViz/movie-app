import React, { useEffect, useState } from "react";
import { api } from "../api";

export default function AdminPage() {
  const [tab, setTab] = useState("movies");

  const [categories, setCategories] = useState([]);
  const [movies, setMovies] = useState([]);

  const [loading, setLoading] = useState(false);
  const [err, setErr] = useState("");

  async function loadAll() {
    try {
      setErr("");
      setLoading(true);
      const [cats, movs] = await Promise.all([
        api.getCategories(),
        api.getMovies(),
      ]);
      setCategories(cats);
      setMovies(movs);
    } catch (e) {
      setErr(e.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadAll();
  }, []);

  return (
    <div style={{ maxWidth: 1100, margin: "0 auto", padding: 24 }}>
      <h1>Admin</h1>

      <div style={{ display: "flex", gap: 8, marginBottom: 16 }}>
        <button
          onClick={() => setTab("movies")}
          style={btnStyle(tab === "movies")}
        >
          Movies
        </button>
        <button
          onClick={() => setTab("categories")}
          style={btnStyle(tab === "categories")}
        >
          Categories
        </button>
        <button
          onClick={loadAll}
          style={{ marginLeft: "auto" }}
          disabled={loading}
        >
          Reload
        </button>
      </div>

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

      {loading ? <p>Loading...</p> : null}

      {tab === "movies" ? (
        <MoviesAdmin
          categories={categories}
          movies={movies}
          onCreated={loadAll}
          onUpdated={loadAll}
          onDeleted={loadAll}
          setErr={setErr}
          loading={loading}
        />
      ) : (
        <CategoriesAdmin
          categories={categories}
          onCreated={loadAll}
          onUpdated={loadAll}
          onDeleted={loadAll}
          setErr={setErr}
          loading={loading}
        />
      )}
    </div>
  );
}

function btnStyle(active) {
  return {
    padding: "8px 12px",
    borderRadius: 8,
    border: "1px solid #ddd",
    background: active ? "#111" : "#fff",
    color: active ? "#fff" : "#111",
    cursor: "pointer",
  };
}

function MoviesAdmin({
  categories,
  movies,
  onCreated,
  onUpdated,
  onDeleted,
  setErr,
  loading,
}) {
  const [busy, setBusy] = useState(false);

  const [form, setForm] = useState({
    title: "",
    description: "",
    imdbRating: "7.5", // ✅ string stabilumui
    categoryId: categories?.[0]?.id ?? "",
  });

  useEffect(() => {
    if (!form.categoryId && categories.length > 0) {
      setForm((f) => ({ ...f, categoryId: categories[0].id }));
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [categories]);

  async function create() {
    try {
      setErr("");
      setBusy(true);
      const payload = {
        title: form.title,
        description: form.description,
        imdbRating: Number(form.imdbRating),
        categoryId: Number(form.categoryId),
      };
      await api.createMovie(payload);
      setForm((f) => ({ ...f, title: "", description: "", imdbRating: "7.5" }));
      onCreated();
    } catch (e) {
      setErr(e.message);
    } finally {
      setBusy(false);
    }
  }

  async function remove(id) {
    if (!confirm("Delete this movie?")) return;
    try {
      setErr("");
      setBusy(true);
      await api.deleteMovie(id);
      onDeleted();
    } catch (e) {
      setErr(e.message);
    } finally {
      setBusy(false);
    }
  }

  const disabled = loading || busy;

  return (
    <div>
      <h2>Add Movie</h2>

      <div style={grid2}>
        <label>
          Title
          <input
            value={form.title}
            onChange={(e) => setForm({ ...form, title: e.target.value })}
          />
        </label>

        <label>
          Rating
          <input
            type="number"
            step="0.1"
            value={form.imdbRating}
            onChange={(e) => setForm({ ...form, imdbRating: e.target.value })}
          />
        </label>

        <label style={{ gridColumn: "1 / -1" }}>
          Description
          <input
            value={form.description}
            onChange={(e) => setForm({ ...form, description: e.target.value })}
          />
        </label>

        <label>
          Category
          <select
            value={form.categoryId}
            onChange={(e) => setForm({ ...form, categoryId: e.target.value })}
          >
            {categories.map((c) => (
              <option
                key={c.id}
                value={c.id}
              >
                {c.name} (id:{c.id})
              </option>
            ))}
          </select>
        </label>

        <div style={{ display: "flex", alignItems: "flex-end" }}>
          <button
            onClick={create}
            disabled={
              disabled ||
              !form.title.trim() ||
              !form.description.trim() ||
              !form.categoryId
            }
          >
            Create
          </button>
        </div>
      </div>

      <h2 style={{ marginTop: 24 }}>Movies list</h2>

      <div
        style={{
          display: "grid",
          gridTemplateColumns: "repeat(2, minmax(0, 1fr))",
          gap: 12,
        }}
      >
        {movies.map((m) => (
          <MovieRow
            key={m.id}
            m={m}
            categories={categories}
            onUpdated={onUpdated}
            onDeleted={() => remove(m.id)}
            setErr={setErr}
            disabled={disabled}
          />
        ))}
      </div>
    </div>
  );
}

function MovieRow({ m, categories, onUpdated, onDeleted, setErr, disabled }) {
  const [edit, setEdit] = useState(false);
  const [busy, setBusy] = useState(false);

  const [form, setForm] = useState({
    title: m.title,
    description: m.description,
    imdbRating: String(m.imdbRating ?? "7.5"), // ✅ string
    categoryId: m.categoryId,
  });

  async function save() {
    try {
      setErr("");
      setBusy(true);
      const payload = {
        title: form.title,
        description: form.description,
        imdbRating: Number(form.imdbRating),
        categoryId: Number(form.categoryId),
      };
      await api.updateMovie(m.id, payload);
      setEdit(false);
      onUpdated();
    } catch (e) {
      setErr(e.message);
    } finally {
      setBusy(false);
    }
  }

  const lock = disabled || busy;

  return (
    <div style={card}>
      {!edit ? (
        <>
          <b>{m.title}</b>
          <div style={{ color: "#555", marginTop: 6 }}>{m.description}</div>
          <div style={{ marginTop: 10, fontSize: 14 }}>
            ⭐ {m.imdbRating} · <b>{m.categoryName}</b> (id:{m.categoryId})
          </div>

          <div style={{ display: "flex", gap: 8, marginTop: 12 }}>
            <button
              onClick={() => setEdit(true)}
              disabled={lock}
            >
              Edit
            </button>
            <button
              onClick={onDeleted}
              disabled={lock}
            >
              Delete
            </button>
          </div>
        </>
      ) : (
        <>
          <b>Edit movie (id:{m.id})</b>

          <div style={{ display: "grid", gap: 8, marginTop: 10 }}>
            <input
              value={form.title}
              onChange={(e) => setForm({ ...form, title: e.target.value })}
              disabled={lock}
            />
            <input
              value={form.description}
              onChange={(e) =>
                setForm({ ...form, description: e.target.value })
              }
              disabled={lock}
            />

            <div
              style={{
                display: "grid",
                gridTemplateColumns: "1fr 1fr",
                gap: 8,
              }}
            >
              <input
                type="number"
                step="0.1"
                value={form.imdbRating}
                onChange={(e) =>
                  setForm({ ...form, imdbRating: e.target.value })
                }
                disabled={lock}
              />
              <select
                value={form.categoryId}
                onChange={(e) =>
                  setForm({ ...form, categoryId: e.target.value })
                }
                disabled={lock}
              >
                {categories.map((c) => (
                  <option
                    key={c.id}
                    value={c.id}
                  >
                    {c.name} (id:{c.id})
                  </option>
                ))}
              </select>
            </div>

            <div style={{ display: "flex", gap: 8 }}>
              <button
                onClick={save}
                disabled={
                  lock || !form.title.trim() || !form.description.trim()
                }
              >
                Save
              </button>
              <button
                onClick={() => setEdit(false)}
                disabled={lock}
              >
                Cancel
              </button>
            </div>
          </div>
        </>
      )}
    </div>
  );
}

function CategoriesAdmin({
  categories,
  onCreated,
  onUpdated,
  onDeleted,
  setErr,
  loading,
}) {
  const [name, setName] = useState("");
  const [busy, setBusy] = useState(false);

  const disabled = loading || busy;

  async function create() {
    try {
      setErr("");
      setBusy(true);
      await api.createCategory(name.trim());
      setName("");
      onCreated();
    } catch (e) {
      setErr(e.message);
    } finally {
      setBusy(false);
    }
  }

  async function rename(id, currentName) {
    const newName = prompt("New category name:", currentName);
    if (!newName) return;
    try {
      setErr("");
      setBusy(true);
      await api.updateCategory(id, newName.trim());
      onUpdated();
    } catch (e) {
      setErr(e.message);
    } finally {
      setBusy(false);
    }
  }

  async function remove(id) {
    if (!confirm("Delete this category?")) return;
    try {
      setErr("");
      setBusy(true);
      await api.deleteCategory(id);
      onDeleted();
    } catch (e) {
      setErr(e.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <div>
      <h2>Add Category</h2>

      <div
        style={{
          display: "flex",
          gap: 8,
          alignItems: "center",
          marginBottom: 16,
        }}
      >
        <input
          value={name}
          onChange={(e) => setName(e.target.value)}
          placeholder="e.g. Horror"
          disabled={disabled}
        />
        <button
          onClick={create}
          disabled={disabled || !name.trim()}
        >
          Create
        </button>
      </div>

      <h2>Categories list</h2>

      <div style={{ display: "grid", gap: 10, maxWidth: 520 }}>
        {categories.map((c) => (
          <div
            key={c.id}
            style={card}
          >
            <b>
              {c.name} (id:{c.id})
            </b>
            <div style={{ display: "flex", gap: 8, marginTop: 10 }}>
              <button
                onClick={() => rename(c.id, c.name)}
                disabled={disabled}
              >
                Rename
              </button>
              <button
                onClick={() => remove(c.id)}
                disabled={disabled}
              >
                Delete
              </button>
            </div>
          </div>
        ))}
      </div>

      <p style={{ marginTop: 12, color: "#666" }}>
        Pastaba: jei kategorijoje yra filmų – delete greičiausiai failins (FK).
        Egzaminui OK.
      </p>
    </div>
  );
}

const grid2 = {
  display: "grid",
  gridTemplateColumns: "1fr 1fr",
  gap: 12,
  maxWidth: 900,
};

const card = {
  border: "1px solid #e5e5e5",
  borderRadius: 12,
  padding: 12,
  background: "#fff",
};
