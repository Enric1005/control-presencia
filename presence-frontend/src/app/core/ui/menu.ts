import { Session, canPunch, isManager } from '../domain/session';
import { IconName } from './icon';

export interface MenuItem {
  readonly path: string;
  readonly label: string;
  readonly icon: IconName;
}

const punching: MenuItem[] = [{ path: '/punching', label: 'Fichar', icon: 'clock' }];

const scheduling: MenuItem[] = [
  { path: '/scheduling/centers', label: 'Centros', icon: 'building' },
  { path: '/scheduling/employees', label: 'Empleados', icon: 'people' },
  { path: '/scheduling/plans', label: 'Horarios', icon: 'calendar' },
];

export function menuFor(session: Session): MenuItem[] {
  return [...(canPunch(session) ? punching : []), ...(isManager(session) ? scheduling : [])];
}
