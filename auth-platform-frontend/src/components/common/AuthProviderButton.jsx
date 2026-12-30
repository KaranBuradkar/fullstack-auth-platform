
export default function AuthProviderButton({
  icon,
  label,
  onClick,
}) {
  return (
    <div className="py-2">
      <button
        type="button"
        onClick={onClick}
        className="w-full flex items-center justify-center gap-3 bg-white border border-ink/10 rounded-xl py-3 font-medium text-ink hover:shadow-card hover:border-ink/20 transition-all active:scale-[0.99]"
      >
        {icon}
        {label}
      </button>
    </div>
  );
}
