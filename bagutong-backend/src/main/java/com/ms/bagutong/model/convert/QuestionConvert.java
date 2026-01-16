package com.ms.bagutong.model.convert;
import com.ms.bagutong.model.entity.Question;
import com.ms.bagutong.model.entity.QuestionDoc;

public class QuestionConvert {
    public static QuestionDoc toDoc(Question q) {
        QuestionDoc doc = new QuestionDoc();
        doc.setId(q.getId());
        doc.setTitle(q.getTitle());
        doc.setContent(q.getContent());
        doc.setAnswer(q.getAnswer());
        doc.setUserId(q.getUserId());
        doc.setViewCount(q.getViewCount());
        doc.setPriority(q.getPriority());
        doc.setSource(q.getSource());
        doc.setLikeCount(q.getLikeCount());
        doc.setEditTime(q.getEditTime());
        doc.setCreateTime(q.getCreateTime());
        doc.setUpdateTime(q.getUpdateTime());
        doc.setIsDelete(q.getIsDelete());
        doc.setTags(q.getTags());
        return doc;
    }

    public static Question toEntity(QuestionDoc questionDoc) {
        Question question = new Question();
        question.setId(questionDoc.getId());
        question.setTitle(questionDoc.getTitle());
        question.setContent(questionDoc.getContent());
        question.setAnswer(questionDoc.getAnswer());
        question.setUserId(questionDoc.getUserId());
        question.setViewCount(questionDoc.getViewCount());
        question.setPriority(questionDoc.getPriority());
        question.setSource(questionDoc.getSource());
        question.setLikeCount(questionDoc.getLikeCount());
        question.setEditTime(questionDoc.getEditTime());
        question.setCreateTime(questionDoc.getCreateTime());
        question.setUpdateTime(questionDoc.getUpdateTime());
        question.setIsDelete(questionDoc.getIsDelete());
        if (questionDoc.getTags() != null) {
            question.setTags(String.join(",", questionDoc.getTags()));
        }
        return question;
    }
}
