export interface MovieCreate {
  title: string;
  category: string;
  duration: number;
}

export interface Movie extends MovieCreate {
  id: string;
}
