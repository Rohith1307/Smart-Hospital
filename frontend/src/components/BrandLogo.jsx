import { LogoFull } from '../assets';
import LogoDark from '../assets/images/brand/medicore-logo-dark.svg';

export default function BrandLogo({ dark = false, className = '', alt = 'MediCore AI' }) {
  return <img src={dark ? LogoDark : LogoFull} alt={alt} className={`brand-logo w-auto ${className}`} />;
}
