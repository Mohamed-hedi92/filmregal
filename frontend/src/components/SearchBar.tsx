interface SearchBarProps {
  value: string;
  onChange: (value: string) => void;
}

export default function SearchBar({ value, onChange }: SearchBarProps) {
  return (
    <input
      className="search"
      type="search"
      placeholder="Titel oder Kategorie suchen"
      aria-label="Titel oder Kategorie suchen"
      value={value}
      onChange={(e) => onChange(e.target.value)}
    />
  );
}
