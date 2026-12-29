import { continuousKind } from './continuous-fields';
import { rotatingKind } from './rotating-fields';
import { ScheduleKind } from './schedule-kind';
import { splitKind } from './split-fields';

export function scheduleKinds(): ScheduleKind[] {
  return [continuousKind(), splitKind(), rotatingKind()];
}
