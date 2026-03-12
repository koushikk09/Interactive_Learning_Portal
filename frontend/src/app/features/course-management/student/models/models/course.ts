export interface Course {

  id:number;
  title:string;

  exam:{
    id:number;
    name:string;
  };

  subject:{
    id:number;
    name:string;
    description:string;
  };

}