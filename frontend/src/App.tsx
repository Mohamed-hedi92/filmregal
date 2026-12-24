import { useEffect, useState } from 'react';
import type { Movie, MovieCreate } from './types/Movie';
import { createMovie, deleteMovie, fetchMovies, updateMovie } from './services/movieApi';
import MovieForm from './components/MovieForm';
import MovieList from './components/MovieList';
import SearchBar from './components/SearchBar';
import './App.css';

function App() {
  const [movies, setMovies] = useState<Movie[] | null>(null);
  const [editing, setEditing] = useState<Movie | null>(null);
  const [search, setSearch] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    fetchMovies().then(setMovies, (e: Error) => setError(e.message));
  }, []);

  /** Führt eine Änderung aus und meldet, ob sie geklappt hat. */
  const attempt = async (change: () => Promise<void>): Promise<boolean> => {
    try {
      await change();
      setError('');
      return true;
    } catch (e) {
      setError((e as Error).message);
      return false;
    }
  };

  const save = (data: MovieCreate) =>
    attempt(async () => {
      if (editing) {
        const saved = await updateMovie(editing.id, data);
        setMovies((all) => (all ?? []).map((m) => (m.id === saved.id ? saved : m)));
        setEditing(null);
      } else {
        const saved = await createMovie(data);
        setMovies((all) => [...(all ?? []), saved]);
      }
    });

  const remove = (movie: Movie) =>
    attempt(async () => {
      await deleteMovie(movie.id);
      setMovies((all) => (all ?? []).filter((m) => m.id !== movie.id));
      if (editing?.id === movie.id) setEditing(null);
    });

  const term = search.trim().toLowerCase();
  const visible = (movies ?? []).filter(
    (m) => m.title.toLowerCase().includes(term) || m.category.toLowerCase().includes(term),
  );
  const minutes = visible.reduce((sum, m) => sum + m.duration, 0);

  return (
    <div className="app">
      <header className="app-header">
        <div>
          <h1>Filmregal</h1>
          <p className="summary">
            {movies === null
              ? 'Wird geladen'
              : `${visible.length} ${visible.length === 1 ? 'Film' : 'Filme'}, ${Math.floor(minutes / 60)} Std. ${minutes % 60} Min.`}
          </p>
        </div>
        <SearchBar value={search} onChange={setSearch} />
      </header>

      <main>
        {error && <p className="error" role="alert">{error}</p>}
        <MovieForm
          key={editing?.id ?? 'new'}
          movie={editing}
          categories={[...new Set((movies ?? []).map((m) => m.category))]}
          onSubmit={save}
          onCancel={() => setEditing(null)}
        />
        <MovieList movies={visible} onEdit={setEditing} onDelete={remove} />
        {movies !== null && visible.length === 0 && (
          <p className="empty">
            {movies.length === 0
              ? 'Dein Regal ist leer. Stell oben den ersten Film hinein.'
              : `Kein Film passt zu „${search.trim()}“.`}
          </p>
        )}
      </main>

      <footer>
        Quarkus, MongoDB und React. Jeder Besucher hat sein eigenes Regal.{' '}
        <a href="https://github.com/Mohamed-hedi92/filmregal">Quellcode</a>
      </footer>
    </div>
  );
}

export default App;
