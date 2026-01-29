import { http } from "./http";

export const movieApi = {
  health: () => http("/api/health"),
  categories: () => http("/api/categories"),
  movies: (query = "") => http(`/api/movies${query}`), // pvz: ?query=inter arba ?categoryId=3
  commentsByMovie: (movieId) => http(`/api/movies/${movieId}/comments`),
};
