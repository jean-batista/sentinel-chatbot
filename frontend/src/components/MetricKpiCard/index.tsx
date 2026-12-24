interface MetricKpiCardProps {
  label: string;
  value: string;
  valueColor?: string;
  sub: string;
  subColor?: string;
}

export const MetricKpiCard = ({
  label,
  value,
  valueColor = 'text-white',
  sub,
  subColor = 'text-neutral-500',
}: MetricKpiCardProps) => {
  return (
    <div className='rounded-3xl border border-white/5 bg-neutral-900/70 p-6 backdrop-blur-md'>
      <p className='mb-1 text-[10px] font-bold uppercase tracking-widest text-neutral-500'>
        {label}
      </p>
      <h3 className={`text-3xl font-bold ${valueColor}`}>{value}</h3>
      <p className={`mt-2 text-xs font-bold ${subColor}`}>{sub}</p>
    </div>
  );
};
