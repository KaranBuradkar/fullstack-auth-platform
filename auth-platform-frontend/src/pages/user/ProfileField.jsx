
const ProfileField = ({ label, value, badge }) => {
    return (
        <div className="flex flex-col gap-1 px-4 py-3 sm:flex-row sm:items-center sm:justify-between">
            <span className="text-sm text-slate-500">
                {label}
            </span>

            {badge !== undefined ? (
                <span
                    className={`inline-flex w-fit rounded-full px-2.5 py-1 text-xs font-semibold ${
                        badge
                            ? "bg-emerald-100 text-emerald-700"
                            : "bg-amber-100 text-amber-700"
                    }`}
                >
                    {value ?? "Unknown"}
                </span>
            ) : (
                <span className="break-all text-sm font-medium text-slate-800 sm:text-right">
                    {value ?? "Not available"}
                </span>
            )}
        </div>
    );
};

export default ProfileField;
