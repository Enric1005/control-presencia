import { LoadDirectory } from './load-directory';
import { ManageAssignments } from './manage-assignments';
import { ManageCenters } from './manage-centers';
import { ManageEmployees } from './manage-employees';
import { ManageExceptions } from './manage-exceptions';
import { ManageGuards } from './manage-guards';
import { ManageSchedules } from './manage-schedules';

export const schedulingUseCases = [
  LoadDirectory,
  ManageAssignments,
  ManageCenters,
  ManageEmployees,
  ManageExceptions,
  ManageGuards,
  ManageSchedules,
];
