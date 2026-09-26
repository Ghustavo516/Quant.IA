import {RoleEnumDto} from '../enum/role.enum.dto';

export interface LoginResponseVO{

  accessToken: string;

  refreshToken: string;

  username: string;

  roleEnum: RoleEnumDto;

  expiresAt: string;

  userId: string
}
