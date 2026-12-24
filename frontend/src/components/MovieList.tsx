import type { Movie } from '../types/Movie';

interface MovieListProps {
  movies: Movie[];
  onEdit: (movie: Movie) => void;
  onDelete: (movie: Movie) => void;
}

const COVERS = 6;

/** Gleiche Kategorie, gleiche Farbe: Die Farbe hängt nur vom Namen ab. */
function coverOf(category: string): number {
  return [...category].reduce((hash, char) => (hash * 7 + char.charCodeAt(0)) % 9973, 0) % COVERS;
}

export default function MovieList({ movies, onEdit, onDelete }: MovieListProps) {
  const categories = [...new Set(movies.map((m) => m.category))].sort((a, b) => a.localeCompare(b, 'de'));

  return categories.map((category) => (
    <section key={category} className="shelf">
      <h2>{category}</h2>
      <ul>
        {movies.filter((m) => m.category === category).map((movie) => (
          <li key={movie.id} className={`movie cover-${coverOf(category)}`}>
            <h3>{movie.title}</h3>
            <p>{movie.duration} Min.</p>
            <div className="movie-actions">
              <button onClick={() => onEdit(movie)} aria-label={`${movie.title} bearbeiten`}>Bearbeiten</button>
              <button onClick={() => onDelete(movie)} aria-label={`${movie.title} löschen`}>Löschen</button>
            </div>
          </li>
        ))}
      </ul>
    </section>
  ));
}
