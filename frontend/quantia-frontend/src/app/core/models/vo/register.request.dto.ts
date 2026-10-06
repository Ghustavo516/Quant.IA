
export class RegisterRequestDto{

  username: string;

  name: string;

  password: string;

  email: string;

  activeUser: boolean

  constructor(username: string, name: string, password: string, email: string) {
    this.username = username;
    this.name = name;
    this.password = password;
    this.email = email;
    this.activeUser = true;
  }
}
