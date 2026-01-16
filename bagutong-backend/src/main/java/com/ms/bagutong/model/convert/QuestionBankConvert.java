package com.ms.bagutong.model.convert;
import com.ms.bagutong.model.entity.QuestionBank;
import com.ms.bagutong.model.entity.QuestionBankDoc;

public class QuestionBankConvert {
    public static QuestionBankDoc toDoc(QuestionBank q) {
        QuestionBankDoc doc = new QuestionBankDoc();
        doc.setId(q.getId());
        doc.setTitle(q.getTitle());
        doc.setDescription(q.getDescription());
        doc.setPicture(q.getPicture());
        doc.setUserId(q.getUserId());
        doc.setViewCount(q.getViewCount());
        doc.setPriority(q.getPriority());
        doc.setEditTime(q.getEditTime());
        doc.setCreateTime(q.getCreateTime());
        doc.setUpdateTime(q.getUpdateTime());
        doc.setIsDelete(q.getIsDelete());
        doc.setIsPublic(q.getIsPublic());
        return doc;
    }

    public static QuestionBank toEntity(QuestionBankDoc questionBankDoc) {
        QuestionBank questionBank = new QuestionBank();
        questionBank.setId(questionBankDoc.getId());
        questionBank.setTitle(questionBankDoc.getTitle());
        questionBank.setDescription(questionBankDoc.getDescription());
        questionBank.setPriority(questionBankDoc.getPriority());
        questionBank.setUserId(questionBankDoc.getUserId());
        questionBank.setViewCount(questionBankDoc.getViewCount());
        questionBank.setPriority(questionBankDoc.getPriority());
        questionBank.setEditTime(questionBankDoc.getEditTime());
        questionBank.setCreateTime(questionBankDoc.getCreateTime());
        questionBank.setUpdateTime(questionBankDoc.getUpdateTime());
        questionBank.setIsDelete(questionBankDoc.getIsDelete());
        questionBank.setIsPublic(questionBankDoc.getIsPublic());
        return questionBank;
    }
}
