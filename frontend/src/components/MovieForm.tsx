import { useEffect, useRef, useState } from 'react';
import type { FormEvent } from 'react';
import type { Movie, MovieCreate } from '../types/Movie';

interface MovieFormProps {
  movie: Movie | null;
  categories: string[];
  onSubmit: (data: MovieCreate) => Promise<boolean>;
  onCancel: () => void;
}

export default function MovieForm({ movie, categories, onSubmit, onCancel }: MovieFormProps) {
  const [title, setTitle] = useState(movie?.title ?? '');
  const [category, setCategory] = useState(movie?.category ?? '');
  const [duration, setDuration] = useState(movie ? String(movie.duration) : '');
  const [saving, setSaving] = useState(false);
  const titleInput = useRef<HTMLInputElement>(null);

  useEffect(() => {
    if (movie) titleInput.current?.focus();
  }, [movie]);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setSaving(true);
    const saved = await onSubmit({ title, category, duration: Number(duration) });
    setSaving(false);
    if (saved && !movie) {
      setTitle('');
      setCategory('');
      setDuration('');
      titleInput.current?.focus();
    }
  };

  return (
    <form className="movie-form" onSubmit={handleSubmit} aria-label={movie ? 'Film bearbeiten' : 'Film hinzufügen'}>
      <label className="wide">
        Titel
        <input ref={titleInput} value={title} onChange={(e) => setTitle(e.target.value)} required maxLength={100} />
      </label>
      <label>
        Kategorie
        <input value={category} onChange={(e) => setCategory(e.target.value)} required maxLength={40} list="categories" />
      </label>
      <datalist id="categories">
        {categories.map((c) => <option key={c} value={c} />)}
      </datalist>
      <label className="narrow">
        Minuten
        <input type="number" value={duration} onChange={(e) => setDuration(e.target.value)} required min={1} max={1000} />
      </label>
      <div className="form-actions">
        <button type="submit" className="btn-primary" disabled={saving}>
          {movie ? 'Speichern' : 'Ins Regal stellen'}
        </button>
        {movie && <button type="button" onClick={onCancel}>Abbrechen</button>}
      </div>
    </form>
  );
}
