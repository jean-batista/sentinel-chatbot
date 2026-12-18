type Color = 'green' | 'blue' | 'cyan' | 'indigo' | 'orange' | 'red';

type CustomCircleIconProps = {
  content: string;
  color: Color;
};

export const CardWithCircle = ({ content, color }: CustomCircleIconProps) => {
  return (
    <span className='tech-pill px-6 py-3 rounded-xl border border-neutral-800 flex items-center gap-2'>
      <span className={`w-2 h-2 rounded-full bg-${color}-500`}></span> {content}
    </span>
  );
};
