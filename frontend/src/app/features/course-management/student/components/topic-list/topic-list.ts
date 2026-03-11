import { Component,OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute,Router } from '@angular/router';
import { TopicService } from '../../services/topic-service';
import { Topic } from '../../models/models/topic';

@Component({
 selector:'app-topic-list',
 standalone:true,
 imports:[CommonModule],
 templateUrl:'./topic-list.html'
})
export class TopicListComponent implements OnInit{

 topics:Topic[]=[];
 subjectId!:number;

 constructor(
  private route:ActivatedRoute,
  private topicService:TopicService,
  private router:Router
 ){}

 ngOnInit(){

  this.subjectId=Number(this.route.snapshot.paramMap.get('subjectId'));

  this.topicService.getTopics(this.subjectId)
  .subscribe(data=>{
    this.topics=data;
  });

 }

}
