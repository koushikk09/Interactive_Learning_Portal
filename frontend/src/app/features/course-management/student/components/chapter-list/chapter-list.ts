import { Component, OnInit} from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { ChapterService } from '../../services/chapter-service';
import { Chapter } from '../../models/models/chapter';

@Component({
 selector:'app-chapter-list',
 standalone:true,
 imports:[CommonModule],
 templateUrl:'./chapter-list.html'
})
export class ChapterListComponent implements OnInit{

 chapters:Chapter[]=[];
 topicId!:number;

 constructor(
  private route:ActivatedRoute,
  private chapterService:ChapterService
 ){}

 ngOnInit(){

  this.topicId=Number(this.route.snapshot.paramMap.get('topicId'));

  this.chapterService.getChapters(this.topicId)
  .subscribe(data=>{
    this.chapters=data;
  });

 }

}
