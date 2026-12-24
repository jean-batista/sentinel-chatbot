interface MetricProgressBarProps {
  label: string;
  value: string;
  percent: number;
  barColor: string;
  textColor: string;
}

export const MetricProgressBar = ({
  label,
  value,
  percent,
  barColor,
  textColor,
}: MetricProgressBarProps) => {
  const clamped = Math.min(100, Math.max(0, percent));

  return (
    <div>
      <div className='mb-2 flex justify-between text-xs'>
        <span className='font-bold text-neutral-400'>{label}</span>
        <span className={`font-bold ${textColor}`}>{value}</span>
      </div>
      <div className='h-2 w-full overflow-hidden rounded-full bg-neutral-900'>
        <div
          className={`h-full transition-all duration-500 ${barColor}`}
          style={{ width: `${clamped}%` }}
        />
      </div>
    </div>
  );
};
