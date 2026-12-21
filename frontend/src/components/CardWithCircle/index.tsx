import type { PillColor } from '../../types/landing';
import { getPillDotColor } from '../../utils/colorConverter';

type CardWithCircleProps = {
  content: string;
  color: PillColor;
};

export const CardWithCircle = ({ content, color }: CardWithCircleProps) => {
  return (
    <span className='tech-pill flex items-center gap-2 rounded-xl border border-neutral-800 px-6 py-3'>
      <span className={`h-2 w-2 rounded-full ${getPillDotColor(color)}`} />
      <span>{content}</span>
    </span>
  );
};