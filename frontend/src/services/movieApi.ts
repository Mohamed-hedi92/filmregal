import type { Movie, MovieCreate } from '../types/Movie';

const API_URL = import.meta.env.VITE_API_URL || '/movies';

const MESSAGES: Record<number, string> = {
  400: 'Bitte prüfe die Angaben: Titel, Kategorie und eine Dauer von 1 bis 1000 Minuten.',
  404: 'Diesen Film gibt es nicht mehr. Lade die Seite neu.',
  409: 'Dein Regal ist voll. Lösche zuerst einen Film.',
};

async function request(path = '', method = 'GET', body?: MovieCreate): Promise<Response> {
  let response: Response;
  try {
    response = await fetch(API_URL + path, {
      method,
      headers: body && { 'Content-Type': 'application/json' },
      body: body && JSON.stringify(body),
    });
  } catch {
    throw new Error('Der Server ist nicht erreichbar. Versuch es gleich noch einmal.');
  }
  if (!response.ok) {
    throw new Error(MESSAGES[response.status] ?? 'Das hat nicht geklappt. Versuch es gleich noch einmal.');
  }
  return response;
}

export async function fetchMovies(): Promise<Movie[]> {
  return (await request()).json();
}

export async function createMovie(movie: MovieCreate): Promise<Movie> {
  return (await request('', 'POST', movie)).json();
}

export async function updateMovie(id: string, movie: MovieCreate): Promise<Movie> {
  return (await request('/' + id, 'PUT', movie)).json();
}

export async function deleteMovie(id: string): Promise<void> {
  await request('/' + id, 'DELETE');
}
