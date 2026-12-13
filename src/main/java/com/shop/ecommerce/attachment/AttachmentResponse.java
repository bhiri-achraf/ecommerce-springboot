package com.shop.ecommerce.attachment;

public record AttachmentResponse(
        int id ,int productId,String label,String url,String externalLink,int position
) {
    public static AttachmentResponse from(Attachment attachment) {
        return new AttachmentResponse(
                attachment.getId(),
                attachment.getProduct().getId(),
                attachment.getLabel(),
                attachment.getUrl(),
                attachment.getExternalLink(),
                attachment.getPosition()
        );
    }
}
