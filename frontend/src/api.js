// frontend/src/api.js
const BASE = ""; // naudojam relative: /api/... (per Vite proxy arba same-origin)

async function request(path, options = {}) {
  const res = await fetch(`${BASE}${path}`, {
    credentials: "include", // ✅ SVARBIAUSIA: siunčia/priima session cookie
    headers: { "Content-Type": "application/json", ...(options.headers || {}) },
    ...options,
  });

  // jei nieko negrąžina (204)
  if (res.status === 204) return null;

  // bandom parse’int JSON; jei nepavyksta – text
  const contentType = res.headers.get("content-type") || "";
  const data = contentType.includes("application/json")
    ? await res.json().catch(() => null)
    : await res.text().catch(() => null);

  if (!res.ok) {
    const msg =
      (data && data.message) ||
      (typeof data === "string" && data) ||
      `${res.status} ${res.statusText}`;
    throw new Error(msg);
  }

  return data;
}

export const api = {
  // Health
  getHealth() {
    return request("/api/health");
  },

  // Categories
  getCategories() {
    return request("/api/categories");
  },
  createCategory(name) {
    return request("/api/categories", {
      method: "POST",
      body: JSON.stringify({ name }),
    });
  },
  updateCategory(id, name) {
    return request(`/api/categories/${id}`, {
      method: "PUT",
      body: JSON.stringify({ name }),
    });
  },
  deleteCategory(id) {
    return request(`/api/categories/${id}`, { method: "DELETE" });
  },

  // Movies
  getMovies(query) {
    const q = (query ?? "").trim();
    const url = q
      ? `/api/movies?query=${encodeURIComponent(q)}`
      : "/api/movies";
    return request(url);
  },
  createMovie(payload) {
    return request("/api/movies", {
      method: "POST",
      body: JSON.stringify(payload),
    });
  },
  updateMovie(id, payload) {
    return request(`/api/movies/${id}`, {
      method: "PUT",
      body: JSON.stringify(payload),
    });
  },
  deleteMovie(id) {
    return request(`/api/movies/${id}`, { method: "DELETE" });
  },
};
